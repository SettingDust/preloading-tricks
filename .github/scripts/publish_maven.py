"""Publish the tagged Gradle distribution to this repository's Maven branch."""
import base64
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import xml.etree.ElementTree as ET

SOURCE = "refs/heads/main"
TARGET = "refs/heads/maven"
GROUP = "settingdust.preloading_tricks"
ARTIFACT = "PreloadingTricks"
TAG = re.compile(r"[0-9]+\.[0-9]+\.[0-9]+")
CHECKSUMS = ("md5", "sha1", "sha256", "sha512")


def git(*args, env=None):
    return subprocess.check_output(["git", *args], env=env)


def remote_ref(url, ref, auth):
    rows = git("ls-remote", url, ref, env=auth).decode().splitlines()
    return dict(row.split("\t")[::-1] for row in rows).get(ref)


def snapshot(directory):
    return {p.relative_to(directory): hashlib.sha256(p.read_bytes()).digest()
            for p in directory.rglob("*") if p.is_file()}


def restore(repo, commit, directory):
    for row in git("--git-dir", repo, "ls-tree", "-rz", commit).split(b"\0"):
        if not row:
            continue
        header, raw = row.split(b"\t", 1)
        mode, kind, blob = header.decode().split()
        parts = raw.decode().split("/")
        if mode != "100644" or kind != "blob" or any(
            not re.fullmatch(r"[A-Za-z0-9_+-][A-Za-z0-9._+-]*", part) for part in parts
        ):
            raise ValueError(f"Unexpected Maven tree entry {raw!r}")
        dest = directory.joinpath(*parts)
        dest.parent.mkdir(parents=True, exist_ok=True)
        with dest.open("xb") as out:
            subprocess.run(["git", "--git-dir", repo, "cat-file", "blob", blob],
                           stdout=out, check=True)


def validate(folder, version):
    coordinates_expected = [GROUP, ARTIFACT, version]
    prefix = f"{ARTIFACT}-{version}"
    pom = ET.parse(folder / f"{prefix}.pom")
    coordinates = [pom.findtext(f"{{*}}{field}") for field in ("groupId", "artifactId", "version")]
    if coordinates != coordinates_expected:
        raise ValueError(f"Incorrect POM coordinates {coordinates}")
    module = json.loads((folder / f"{prefix}.module").read_bytes())
    if [module["component"][field] for field in ("group", "module", "version")] != coordinates:
        raise ValueError("Incorrect Gradle module coordinates")
    expected = {f"{prefix}{ext}" for ext in (".jar", "-sources.jar", ".module", ".pom")}
    for variant in module["variants"]:
        for item in variant.get("files", []):
            name = item["url"]
            if Path(name).name != name or not name.startswith(prefix):
                raise ValueError(f"Unexpected variant URL {name}")
            data = (folder / name).read_bytes()
            if len(data) != item["size"] or hashlib.sha512(data).hexdigest() != item["sha512"]:
                raise ValueError(f"Variant file mismatch {name}")
            expected.add(name)
    for name in expected:
        if Path(name).name != name or not name.startswith(prefix):
            raise ValueError(f"Unexpected artifact name {name}")
        data = (folder / name).read_bytes()
        if not data:
            raise ValueError(f"Empty artifact {name}")
        for algo in CHECKSUMS:
            digest = (folder / f"{name}.{algo}").read_text().strip()
            if digest != hashlib.new(algo, data).hexdigest():
                raise ValueError(f"Incorrect {algo} for {name}")
    metadata = ET.parse(folder.parent / "maven-metadata.xml")
    if version not in [node.text for node in metadata.findall(".//version")]:
        raise ValueError("Version missing from repository metadata")


def publish(temp, url, auth, sha, version):
    tag = f"refs/tags/{version}"
    tag_id = git("rev-parse", tag).decode().strip()

    def current():
        return remote_ref(url, SOURCE, auth) == sha and remote_ref(url, tag, auth) == tag_id

    if not current():
        return "stale"
    repo, candidate = temp / "repo.git", temp / "candidate"
    candidate.mkdir()
    git("init", "--bare", repo)
    def bare(*args, **kwargs):
        return git("--git-dir", repo, *args, **kwargs)

    base = remote_ref(url, TARGET, auth)
    if base:
        bare("fetch", "--no-tags", url, TARGET, env=auth)
        if bare("rev-parse", "FETCH_HEAD").decode().strip() != base:
            raise RuntimeError("Maven branch changed during fetch")
        restore(repo, base, candidate)
    folder = candidate.joinpath(*GROUP.split("."), ARTIFACT, version)
    existing = folder.exists()
    if existing:
        previous = snapshot(folder)
        shutil.rmtree(folder)
    wrapper = ["cmd.exe", "/d", "/c", "gradlew.bat"] if os.name == "nt" else ["./gradlew"]
    subprocess.run([*wrapper, "publishMavenPublicationToCandidateRepository", f"-PmavenCandidate={candidate}"], check=True)
    validate(folder, version)
    if existing and previous != snapshot(folder):
        raise ValueError(f"Release {version} already exists with different files")
    if not current():
        return "stale"
    if existing:
        if remote_ref(url, TARGET, auth) != base:
            raise RuntimeError("Maven branch changed during verification")
        print(f"{GROUP}:{ARTIFACT}:{version} source={sha} maven={base}")
        return "no-change"
    bare("--work-tree", candidate, "-c", "core.autocrlf=false", "add", "-f", "--all", "--", candidate)
    tree = bare("write-tree").decode().strip()
    commit = bare("-c", "user.name=github-actions[bot]", "-c",
                  "user.email=41898282+github-actions[bot]@users.noreply.github.com",
                  "commit-tree", tree, *(["-p", base] if base else []),
                  "-m", f"Publish {GROUP}:{ARTIFACT}:{version} from {sha}").decode().strip()
    if not current():
        return "stale"
    try:
        bare("push", url, f"{commit}:{TARGET}", env=auth)
    except subprocess.CalledProcessError:
        if remote_ref(url, TARGET, auth) != commit:
            raise
    print(f"{GROUP}:{ARTIFACT}:{version} source={sha} maven={commit}")
    return "published"


def main():
    token = os.environ.pop("GITHUB_TOKEN")
    credential = base64.b64encode(f"x-access-token:{token}".encode()).decode()
    auth = dict(os.environ, GIT_CONFIG_COUNT="1",
                GIT_CONFIG_KEY_0="http.https://github.com/.extraheader",
                GIT_CONFIG_VALUE_0=f"AUTHORIZATION: basic {credential}")
    sha, ref = os.environ["GITHUB_SHA"], os.environ["GITHUB_REF"]
    event = os.environ["GITHUB_EVENT_NAME"]
    if git("rev-parse", "HEAD").decode().strip() != sha:
        raise ValueError("Checkout differs from event SHA")
    tags = [t for t in git("tag", "--points-at", sha).decode().splitlines() if TAG.fullmatch(t)]
    if event == "push" and ref.startswith("refs/tags/") and ref[10:] in tags:
        version = ref[10:]
    elif event == "workflow_dispatch" and ref == SOURCE and len(tags) == 1:
        version = tags[0]
    else:
        raise ValueError("Select main at a numeric release tag, or push a numeric release tag")
    url = f"https://github.com/{os.environ['GITHUB_REPOSITORY']}.git"
    with tempfile.TemporaryDirectory() as directory:
        result = publish(Path(directory), url, auth, sha, version)
    print(result)
    with open(os.environ["GITHUB_OUTPUT"], "a") as output:
        print(f"result={result}", file=output)


if __name__ == "__main__":
    main()
