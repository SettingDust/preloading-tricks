fix: `setAccessible` for `setMod`

## [4.0.1] - 2026-12-21
### :bug: Bug Fixes
- [`7648542`](https://github.com/SettingDust/preloading-tricks/commit/7648542cb5374c60c1463062310db01e6efc5226) - honor dependency source module names *(commit by [@SettingDust](https://github.com/SettingDust))*


## [4.0.0] - 2026-12-17
### :boom: BREAKING CHANGES
- due to [`6bd3062`](https://github.com/SettingDust/preloading-tricks/commit/6bd3062b9809dffe3f0ca41ccc70e75730a2fa53) - integrate local early services into native loader discovery *(commit by [@SettingDust](https://github.com/SettingDust))*:

  Register ADD_EARLY_SERVICES on ForgeLikePreloadingCallbacks and supply regular local JARs instead of nested entries.


### :sparkles: New Features
- [`6bd3062`](https://github.com/SettingDust/preloading-tricks/commit/6bd3062b9809dffe3f0ca41ccc70e75730a2fa53) - **forgelike**: integrate local early services into native loader discovery *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`5c1114f`](https://github.com/SettingDust/preloading-tricks/commit/5c1114fa6be07d60debc7f67533cadb494380525) - **api**: accept explicit versions for virtual mods *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.8.2] - 2026-12-17
### :bug: Bug Fixes
- [`ceee068`](https://github.com/SettingDust/preloading-tricks/commit/ceee06803abee52977b6c4388c506e5f212e2c97) - **release**: restore file groups and version ranges *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d78e651`](https://github.com/SettingDust/preloading-tricks/commit/d78e651d08793210782c25cf77e401b69730636f) - filter ForgeVariant before JarJar selection *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.8.0] - 2026-12-08
### :sparkles: New Features
- [`a70064c`](https://github.com/SettingDust/preloading-tricks/commit/a70064c38632032e4158818dd83b337d29f8f974) - extend Minecraft support through 26.3 *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`766dfa0`](https://github.com/SettingDust/preloading-tricks/commit/766dfa0acef5a48053dd7ad992a5ff0d5605bb3d) - **neoforge**: support FML EarlyBootstrapper *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`dc1fc6f`](https://github.com/SettingDust/preloading-tricks/commit/dc1fc6f9fc335bf039e609ec0ec2294bbdfb4632) - **build**: exclude run targets from common stubs *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`1e29d40`](https://github.com/SettingDust/preloading-tricks/commit/1e29d408c0a6c23a147a8b234e1a006fdf125f1b) - **forge**: skip rediscovered service jar *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`b032816`](https://github.com/SettingDust/preloading-tricks/commit/b03281646442e30a17e0a0fd9334d0111e2a481d) - **build**: generate only the flat final sources jar *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`33fcbf5`](https://github.com/SettingDust/preloading-tricks/commit/33fcbf5e52aacc4273125e2970668fca28d73608) - **release**: declare runtime environments and support Minecraft below 26.5 *(commit by [@SettingDust](https://github.com/SettingDust))*

### :white_check_mark: Tests
- [`a827e7b`](https://github.com/SettingDust/preloading-tricks/commit/a827e7b73378e765614df76d7e28b63f4553d3a1) - add native server GameTests across loaders *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7c3f5d3`](https://github.com/SettingDust/preloading-tricks/commit/7c3f5d32070f684bb425c01f7078f559de2d7e68) - use native version target GameTests *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.7.3] - 2026-06-29
### :bug: Bug Fixes
- [`9285f5d`](https://github.com/SettingDust/preloading-tricks/commit/9285f5db5cff0f5e958e123a364eea77d32470f4) - transformer error *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.7.1] - 2026-05-26
### :bug: Bug Fixes
- [`7c3f059`](https://github.com/SettingDust/preloading-tricks/commit/7c3f05906a032cee83bff08c5c9978b3616b9b8b) - **build**: correct embed configuration attributes and resource inclusion for jar tasks *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`3d8e46a`](https://github.com/SettingDust/preloading-tricks/commit/3d8e46a3e11097341fb885cbc18835749b3fe116) - **build**: reconcile copier topology *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.7.0] - 2026-05-24
### :sparkles: New Features
- [`6bc4e54`](https://github.com/SettingDust/preloading-tricks/commit/6bc4e54d8bdf25b2b60ede84312439eeefc15879) - add NeoForgeAdapter to use right java version on older NF *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.6.3] - 2026-05-21
### :bug: Bug Fixes
- [`155757b`](https://github.com/SettingDust/preloading-tricks/commit/155757b45540625866043148cedda3e96ad5f90f) - wrong resolver transformer 2 *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.6.2] - 2026-05-21
### :bug: Bug Fixes
- [`dd19a79`](https://github.com/SettingDust/preloading-tricks/commit/dd19a79944a2110d8f39a26b6668b97fec2df997) - wrong resolver transformer *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.6.0] - 2026-05-11
### :bug: Bug Fixes
- [`80ece07`](https://github.com/SettingDust/preloading-tricks/commit/80ece0783e5514de4239baacb8c6b42311a113b4) - restore module injector api files *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`089c55e`](https://github.com/SettingDust/preloading-tricks/commit/089c55e6f54e9855d87bdda6be9fcd9d8c8dd4da) - restore build topology after copier update *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`03196c6`](https://github.com/SettingDust/preloading-tricks/commit/03196c6fe0b5dc3e29378e64acbf1f8fc9fde5f5) - obsolete NeoForge callback artifacts *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`9f25b22`](https://github.com/SettingDust/preloading-tricks/commit/9f25b2229375b4a35f75df1884ef84eb7ec74aef) - share list-backed mod manager logic *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`4c719ff`](https://github.com/SettingDust/preloading-tricks/commit/4c719ff9b17791fdc11014153f950f7ac9ebe7bd) - restructure sources into api core shared platform targets *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`058d9ef`](https://github.com/SettingDust/preloading-tricks/commit/058d9ef06864573f9cce46c35fb6ff9c07a6d642) - extract shared target/version constants in build script *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`caaf03e`](https://github.com/SettingDust/preloading-tricks/commit/caaf03ea82be09de76d084fac9f6230b7c9823cd) - deduplicate neoforge dependency excludes and rename run regions *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`eec2d95`](https://github.com/SettingDust/preloading-tricks/commit/eec2d9502958ef5ab2e09c686c91da0514532710) - extract run target MOD_CLASSES env setup *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`5a8bc34`](https://github.com/SettingDust/preloading-tricks/commit/5a8bc34f1b56a14e849417b5190a6a857710cf34) - align forge modlauncher package naming *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`ae282c0`](https://github.com/SettingDust/preloading-tricks/commit/ae282c0d536d32d608c14a782819f14b0043c457) - remove unused entrypoint and module injector leftovers *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`ee23367`](https://github.com/SettingDust/preloading-tricks/commit/ee23367c06c817d390089b7c8ad674fe040c8f42) - copier update checkpoint B *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`5a333b4`](https://github.com/SettingDust/preloading-tricks/commit/5a333b401a4f904cd266b40048a39d884f128d89) - **plans**: add copier update execution artifacts and reconciliation gates *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`83bd560`](https://github.com/SettingDust/preloading-tricks/commit/83bd56075c5dee3252863fa4beca8aab4b145dbe) - remove obsolete copier gate and NeoForge 21.10 setup *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`6757863`](https://github.com/SettingDust/preloading-tricks/commit/675786300d4324b35128561b7b35aef071fef642) - remove plans *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0a66459`](https://github.com/SettingDust/preloading-tricks/commit/0a66459345b486d10ea5dbbeefe4fbc288dc78b4) - remove unused files *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.15] - 2026-05-09
### :bug: Bug Fixes
- [`af9ee68`](https://github.com/SettingDust/preloading-tricks/commit/af9ee68c1ef83621abf771a92a1281e3f87426ba) - build output duplicated classes *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.14] - 2026-05-08
### :bug: Bug Fixes
- [`60cc575`](https://github.com/SettingDust/preloading-tricks/commit/60cc57538057e2f625702d022155a69a5900a8c9) - resolver transformer passing wrong arg *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.12] - 2026-05-01
### :bug: Bug Fixes
- [`00c4709`](https://github.com/SettingDust/preloading-tricks/commit/00c4709e0fa3b2b29d59f401a9d3275d849e50c0) - crash if missing module in configuration *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.11] - 2026-04-29
### :bug: Bug Fixes
- [`4c663c2`](https://github.com/SettingDust/preloading-tricks/commit/4c663c272f37935fa7083ca350eca83107e7c4fb) - **lexforge**: null element exception when finding service class loader *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.9] - 2026-04-01
### :bug: Bug Fixes
- [`9bcfc60`](https://github.com/SettingDust/preloading-tricks/commit/9bcfc60111fe943bf4cd461bf7eb57e1b4dbdc14) - **fabric**: dump duplicate jar info *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.8] - 2026-03-18
### :bug: Bug Fixes
- [`2091c14`](https://github.com/SettingDust/preloading-tricks/commit/2091c14f8716a1f5ebfb20cf138b88ba882cc94b) - avoid exit directly when failing to transform *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.7] - 2026-03-18
### :bug: Bug Fixes
- [`94d0850`](https://github.com/SettingDust/preloading-tricks/commit/94d0850e155820b2dfa107e4d6a6a8f1dd4c584b) - try to fix failing to transform resolver & bump class transform *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.6] - 2026-02-04
### :bug: Bug Fixes
- [`b3e9059`](https://github.com/SettingDust/preloading-tricks/commit/b3e9059f0e9a8c42e3de697edc6c5d726ce2a43f) - **neoforge/modlauncher**: additionalDependencySources isn't working *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.5] - 2026-02-04
### :bug: Bug Fixes
- [`07d49a8`](https://github.com/SettingDust/preloading-tricks/commit/07d49a8b5b9999f7a0209fc54bcc4dd5ff5887ea) - find the module from layer first *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.3] - 2026-02-04
### :bug: Bug Fixes
- [`8fc2bea`](https://github.com/SettingDust/preloading-tricks/commit/8fc2bea0902de1a5ba7b3c502af158dd70a6a087) - concurrent modification exception when modifying graph *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.2] - 2026-01-28
### :sparkles: New Features
- [`c6f51b0`](https://github.com/SettingDust/preloading-tricks/commit/c6f51b075578bbf5d338eb93098543f2b81222eb) - **forgelike**: full url for mod file string *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`481183b`](https://github.com/SettingDust/preloading-tricks/commit/481183bd8a9336282ae5843a0c06759c0eb537f0) - failing to add forgelike transformers *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.1] - 2026-01-26
### :bug: Bug Fixes
- [`28bef8c`](https://github.com/SettingDust/preloading-tricks/commit/28bef8cde733be224e9a7d064d96bdcb55c39ae6) - **forgelike**: avoid loading mods with default type *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.5.0] - 2026-01-26
### :sparkles: New Features
- [`a830830`](https://github.com/SettingDust/preloading-tricks/commit/a8308302ea89372b2d95176e86cfbcfef50a7014) - **forgelike**: log relate modules when resolve configuration failed *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.4.6] - 2026-01-19
### :bug: Bug Fixes
- [`6baae48`](https://github.com/SettingDust/preloading-tricks/commit/6baae4861cf69f6ce37db8da273f53c8f362c864) - allow load entrypoints on boot layer *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`2edd2ad`](https://github.com/SettingDust/preloading-tricks/commit/2edd2adad54c5ced0610b3d0b51ce83dc4b49839) - **fabric**: find the class transform from nest *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.4.5] - 2026-01-05
### :bug: Bug Fixes
- [`128c7b9`](https://github.com/SettingDust/preloading-tricks/commit/128c7b9f8e848dde2d8b7982e3c3173dcc829105) - class transform isn't working for loaded classes without manually retransform *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.4.4] - 2026-01-05
### :bug: Bug Fixes
- [`b9f97e3`](https://github.com/SettingDust/preloading-tricks/commit/b9f97e33d95f002dda5e07ff3913ec87ce7510dc) - **fabric**: stuck when start up *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.4.2] - 2026-01-04
### :sparkles: New Features
- [`568203e`](https://github.com/SettingDust/preloading-tricks/commit/568203e875ae1c4da5bef60b78a0ee8c99e363d2) - **fabric**: support ClassTransformConfig *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.4.1] - 2026-01-03
### :sparkles: New Features
- [`f5d9725`](https://github.com/SettingDust/preloading-tricks/commit/f5d9725d8bb384c2bd74a972fd9764db955231ab) - add MixinsTranslator for class transform for fabric *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.4.0] - 2026-01-03
### :sparkles: New Features
- [`f37d8ee`](https://github.com/SettingDust/preloading-tricks/commit/f37d8ee46f97668a681ccf511c4160a65ecd999b) - **forgelike**: add MixinsTranslator for class transform *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.3.3] - 2025-12-27
### :sparkles: New Features
- [`9bca6ba`](https://github.com/SettingDust/preloading-tricks/commit/9bca6ba0b5f8a7e68c2b79a733397c384715317a) - add sources jar to publishing *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.3.2] - 2025-12-23
### :bug: Bug Fixes
- [`e63f68c`](https://github.com/SettingDust/preloading-tricks/commit/e63f68c55948c405a713a9853e7a5954d9b03f56) - **fabric**: avoid crash when removing mods *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.3.1] - 2025-12-04
### :bug: Bug Fixes
- [`d9bfd08`](https://github.com/SettingDust/preloading-tricks/commit/d9bfd0815ed09b3cc64992c3ce0034eff17db207) - **neoforge/modlauncher**: wrong class name of invoker *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`45a1852`](https://github.com/SettingDust/preloading-tricks/commit/45a185209aecef0fa65ae728f9c4cc3e88d7c541) - **neoforge/fancy_mod_loader**: load the classes in correct class loader *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.3.0] - 2025-12-03
### :sparkles: New Features
- [`e9292ae`](https://github.com/SettingDust/preloading-tricks/commit/e9292aec0a8d8100dd0bbce1f492e44f1c1788e6) - the dependency source api actually work *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.2.3] - 2025-12-03
### :bug: Bug Fixes
- [`3143812`](https://github.com/SettingDust/preloading-tricks/commit/3143812e9d91df1ad838cdf87727283fdd1fcd6c) - show the error when failing to loading service *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.2.2] - 2025-12-03
### :bug: Bug Fixes
- [`be2381f`](https://github.com/SettingDust/preloading-tricks/commit/be2381f5a629f03dc331995fcbffaa6e2b5689d7) - load entrypoints on correct class loader *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.2.1] - 2025-12-03
### :bug: Bug Fixes
- [`e1e5495`](https://github.com/SettingDust/preloading-tricks/commit/e1e54954ed68a5361b2ca626f81e8a0ca866c501) - don't require preloading entrypoint implementations *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.2.0] - 2025-12-03
### :sparkles: New Features
- [`116b6d1`](https://github.com/SettingDust/preloading-tricks/commit/116b6d1b1c32d8d1c079e2e5930e6656597a7fc7) - add `PreloadingEntrypoint` *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.1.0] - 2025-12-02
### :sparkles: New Features
- [`9a085c3`](https://github.com/SettingDust/preloading-tricks/commit/9a085c34809fbbe644f1d93a56eb251d07a84cc9) - add api for append additional dependency sources *(commit by [@SettingDust](https://github.com/SettingDust))*


## [3.0.0] - 2025-12-02
### :recycle: Refactors
- [`52571bb`](https://github.com/SettingDust/preloading-tricks/commit/52571bb18c3a103deac70465778f0785384578df) - redesign the api *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.7.5] - 2025-12-01
### :bug: Bug Fixes
- [`080deb6`](https://github.com/SettingDust/preloading-tricks/commit/080deb6ae68f97cdf2c3336f5eec30cbbe6b4fc7) - avoid preloading callback throw wrong loader *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.7.4] - 2025-12-01
### :bug: Bug Fixes
- [`42663f3`](https://github.com/SettingDust/preloading-tricks/commit/42663f3fa625c1eb6e504b63d2597f2937522349) - **fabric**: passing the right paths *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.7.3] - 2025-12-01
### :bug: Bug Fixes
- [`4d3bdca`](https://github.com/SettingDust/preloading-tricks/commit/4d3bdca7111125f4944826271cf8e44a61326dc5) - **neoforge/modlauncher**: crash by wrong transformer for LanguageProviderLoader *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`eab99b7`](https://github.com/SettingDust/preloading-tricks/commit/eab99b73a579c4f6cf99fcad777565cc30497917) - add loader predicates to avoid crash with mods like connector or kilt *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.7.2] - 2025-12-01
### :bug: Bug Fixes
- [`ad3007c`](https://github.com/SettingDust/preloading-tricks/commit/ad3007cdd1d2d122cec1187b78f1da134d2f83db) - **forgelike**: using bytebuddy agent to avoid `InternalError` crash when load agent *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.7.1] - 2025-11-28
### :sparkles: New Features
- [`b8847ce`](https://github.com/SettingDust/preloading-tricks/commit/b8847cef99242240d24c292e5ce38054450347f9) - make all the service modules read the added boot modules *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.7.0] - 2025-11-28
### :sparkles: New Features
- [`7a9908d`](https://github.com/SettingDust/preloading-tricks/commit/7a9908db7b6f6cba4067a1bbf71aae0c62c85fe3) - add `getById` mod manager api *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.6.1] - 2025-11-28
### :bug: Bug Fixes
- [`d593043`](https://github.com/SettingDust/preloading-tricks/commit/d5930434d9cc301d51d15770f218698ba14d163f) - throw an exception if can't get instrumentation *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.6.0] - 2025-11-27
### :sparkles: New Features
- [`a2ad33d`](https://github.com/SettingDust/preloading-tricks/commit/a2ad33dd4b00a7df8a70ded0ca25c94e52ab3657) - update to fabric loader 0.18.1 *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3ba9b90`](https://github.com/SettingDust/preloading-tricks/commit/3ba9b900d6bd869934ea45a407fc4e64a7461b50) - find the callback implementations in multiple class loaders *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`4a04bb0`](https://github.com/SettingDust/preloading-tricks/commit/4a04bb08bbd59a79f4cca1bb712292eea77a997e) - add missing language adapter callback for forge like *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.5.10] - 2025-11-26
### :wrench: Chores
- [`a1b3842`](https://github.com/SettingDust/preloading-tricks/commit/a1b38424b8f3400d56ac073639b6a902924b2bd1) - update asm fabric loader *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.5.9] - 2025-11-20
### :bug: Bug Fixes
- [`6b6aebb`](https://github.com/SettingDust/preloading-tricks/commit/6b6aebbb0ca3cf8f3d08e27efd2d605310d7d810) - crash with mods includes Reflect *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.5.7] - 2025-11-18
### :bug: Bug Fixes
- [`a65b9cb`](https://github.com/SettingDust/preloading-tricks/commit/a65b9cbc89cad5be2533b33484a85f1ede7f85b3) - remove unused service *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`7032dd8`](https://github.com/SettingDust/preloading-tricks/commit/7032dd8a923c2eac1ec8372f6c7335e36332199d) - **fabric**: crash when setup mods *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`6ae7c62`](https://github.com/SettingDust/preloading-tricks/commit/6ae7c62940862519f7e5d01732e06af2cefa6968) - move the preloading callbacks for neoforge *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.5.6] - 2025-11-16
### :bug: Bug Fixes
- [`4f5817f`](https://github.com/SettingDust/preloading-tricks/commit/4f5817fcd4ad84c6735d84fdf6716e0d1a4c3ddb) - check if there is mod file info in mod *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.5.5] - 2025-11-16
### :bug: Bug Fixes
- [`2520676`](https://github.com/SettingDust/preloading-tricks/commit/2520676b0f9a5f8921e3c20efd0952e20a43ef96) - check the correct class for neoforge 1.21 *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3767aa5`](https://github.com/SettingDust/preloading-tricks/commit/3767aa5262e6c29f526dd6ae500b8ce326e7d519) - check if there is mod infos in mod *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.5.4] - 2025-11-15
### :bug: Bug Fixes
- [`7efcba2`](https://github.com/SettingDust/preloading-tricks/commit/7efcba217494be021976acf5d63b43e9fc93dc58) - crash with puzzlelib *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.5.3] - 2025-11-11
### :bug: Bug Fixes
- [`5fc81cd`](https://github.com/SettingDust/preloading-tricks/commit/5fc81cd97a303ce08825af377180a6f5760f8b52) - **fabric**: compare the origin paths instead of transformed path *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.5.1] - 2025-11-11
### :bug: Bug Fixes
- [`7565c40`](https://github.com/SettingDust/preloading-tricks/commit/7565c4068071de463d0bd6e64adc3e1fe2d34223) - **fabric**: include the language adapters for mods *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.5.0] - 2025-11-11
### :sparkles: New Features
- [`241435a`](https://github.com/SettingDust/preloading-tricks/commit/241435aeb02c4942d89678dbd34eddf326bd6483) - add candidate manager api *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`c5d111e`](https://github.com/SettingDust/preloading-tricks/commit/c5d111eb200a300ba0b00629e73896f37c71244f) - **fabric**: add candidate manager *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`353e72b`](https://github.com/SettingDust/preloading-tricks/commit/353e72b304e64f448c26d797f3209e8fbddea901) - **lexforge**: add candidate manager *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`52590b4`](https://github.com/SettingDust/preloading-tricks/commit/52590b409e345f104c0884e32e74fde96aebe7c0) - **forgelike**: don't move self to boot *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`850643b`](https://github.com/SettingDust/preloading-tricks/commit/850643b17d7d0ab54a39999251afe33a30464d95) - **neoforge/modlauncher**: add candidate manager *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`2ac20b8`](https://github.com/SettingDust/preloading-tricks/commit/2ac20b8573fcbeb9ffd6fbc001924427e1832cab) - **forgelike**: modify the reads after added all the modules *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`f45146e`](https://github.com/SettingDust/preloading-tricks/commit/f45146e936096910c01ed735fe89aaaccc6dfe62) - **forgelike**: find the service in the right class loader *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`fe60811`](https://github.com/SettingDust/preloading-tricks/commit/fe60811ccc43a995485e6bc11558f91389dd7ba0) - **fabric**: filter out the exists mods correctly *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`51ef112`](https://github.com/SettingDust/preloading-tricks/commit/51ef112c4173224bce87a8bb3a93a375c4ff7e57) - **neoforge/modlauncher**: work in dev env *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`6e344d4`](https://github.com/SettingDust/preloading-tricks/commit/6e344d46890c8fd4437907e9215afe69b155d5fd) - **forgelike**: don't load manager implementation on wrong variant *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.4.1] - 2025-11-07
### :sparkles: New Features
- [`5d6b0a2`](https://github.com/SettingDust/preloading-tricks/commit/5d6b0a2f7a1ad32c126e688569ce81db4382f224) - **forgelike**: read the modules after copy *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`4a07435`](https://github.com/SettingDust/preloading-tricks/commit/4a074354f90f150656a4e4a4bfb0b14ea5a1a36e) - **forgelike**: handle the dependencies in mod setup callback *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`5f853f5`](https://github.com/SettingDust/preloading-tricks/commit/5f853f50620f2edd188d26a2a675384e302f4dde) - **neoforge**: don't load the other loaders' services *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`20422f7`](https://github.com/SettingDust/preloading-tricks/commit/20422f73c4374c924dba5e940df458c213b4d0d5) - **neoforge/fancy_mod_loader**: correct the hooks to avoid crash *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.4.0] - 2025-11-01
### :sparkles: New Features
- [`d7d8b16`](https://github.com/SettingDust/preloading-tricks/commit/d7d8b163bcef8b4d0183eb734d3b8d8b4f9b35a5) - add more helper for module class loader modify *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`46349f1`](https://github.com/SettingDust/preloading-tricks/commit/46349f1e376c95715d3b3ad43ab7e081bd3e4812) - implement the module mover *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`0e3aa97`](https://github.com/SettingDust/preloading-tricks/commit/0e3aa9702229a2403c599189c99dff16ffb9ac39) - needn't dummy mod on fabric *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`757f187`](https://github.com/SettingDust/preloading-tricks/commit/757f187c84bd95b0c09ae3052a2ec71bf344646e) - **fabric**: call the setup mods in knot class loader *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0de454c`](https://github.com/SettingDust/preloading-tricks/commit/0de454c022dce2155595800dc3bfc2a76b9ef2cf) - remove the package lookup and resolved roots from source when move *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`0e3d033`](https://github.com/SettingDust/preloading-tricks/commit/0e3d03393d83ecfb98575fb9da356dbe19bffd8f) - don't move module if needn't *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`6db279b`](https://github.com/SettingDust/preloading-tricks/commit/6db279b3ef5e99db74a5c29570487a4258654dc2) - virtual mod module name isn't modid *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`f6ba3d5`](https://github.com/SettingDust/preloading-tricks/commit/f6ba3d54cb333afe456badd55f5e3c7d87ad9ba4) - **forge**: split the plugin layer to add the virtual mod container *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`f3edc4d`](https://github.com/SettingDust/preloading-tricks/commit/f3edc4d465f73e374443e9c655a217678b6c0281) - **neoforge/modlauncher**: add virtual mod container *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`aa2cedc`](https://github.com/SettingDust/preloading-tricks/commit/aa2cedc01166854ba1fa100541178bcac305e1d3) - remove unused plugin module & make the neoforge fancy mod loader virtual mod work *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`db6b5b5`](https://github.com/SettingDust/preloading-tricks/commit/db6b5b50369a37b14a3eb6dbaaf584f7ae72cf7f) - move the neoforge service into modlauncher *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.3.0] - 2025-10-29
### :sparkles: New Features
- [`a217a55`](https://github.com/SettingDust/preloading-tricks/commit/a217a550c15bf69488fa09c2b87e04874b3470bc) - add virtual mod api & add preloading tricks itself *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`d707d15`](https://github.com/SettingDust/preloading-tricks/commit/d707d1549d37c71ce31722f5e2595bfdf9730c7b) - actually work on 1.21 neoforge *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.2] - 2025-10-28
### :bug: Bug Fixes
- [`0e6b900`](https://github.com/SettingDust/preloading-tricks/commit/0e6b9004dd0a1405fd3b33ed070257e61333c700) - actually work on 1.20 forge and 1.21 neoforge *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.1] - 2025-10-26
### :bug: Bug Fixes
- [`552c8f4`](https://github.com/SettingDust/preloading-tricks/commit/552c8f429091b45d5eae1b13ca92a3b786a238de) - remove access widener *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.2.0] - 2025-10-26
### :sparkles: New Features
- [`7fbe4cd`](https://github.com/SettingDust/preloading-tricks/commit/7fbe4cde06a4eb9d8eef1520bc2c609bc2f0dd7c) - add manifest attribute to identify mods shouldn't load on current forge variant *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.1.0] - 2025-10-26
### :sparkles: New Features
- [`31678c2`](https://github.com/SettingDust/preloading-tricks/commit/31678c2797292b31e7ad86f988a0a8da45c4eac6) - prepare for add support to latest NeoForge *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`16189c8`](https://github.com/SettingDust/preloading-tricks/commit/16189c8d2020d832077a43f912e4ea5d8b4a975c) - implement mod manager for forge like modlauncher *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`d878268`](https://github.com/SettingDust/preloading-tricks/commit/d878268cee1f966b74f9af4086d31d2680b149fd) - add mod manager and hook for Fancy mod loader *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`256fad0`](https://github.com/SettingDust/preloading-tricks/commit/256fad06548460ac731652b1b36f4846380449d3) - remove params for ClassTransformLaunchPlugin *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.0.1] - 2025-10-25
### :sparkles: New Features
- [`9b3e430`](https://github.com/SettingDust/preloading-tricks/commit/9b3e4303b767b744f048d0f76e9c2d55d33c8a32) - correct the jar bundle *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`5d73337`](https://github.com/SettingDust/preloading-tricks/commit/5d73337c55a57a564b402b03c923901655bebf01) - remove unused files *(commit by [@SettingDust](https://github.com/SettingDust))*


## [2.0.0] - 2025-10-25
### :sparkles: New Features
- [`1750a79`](https://github.com/SettingDust/preloading-tricks/commit/1750a79d722e312686be25c613495c8af0b133d0) - bootstrap ClassTransform on lexforge *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`19f0157`](https://github.com/SettingDust/preloading-tricks/commit/19f0157e417700a62b88f44a2a635441e41f320b) - implement on lexforge *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`45a06f2`](https://github.com/SettingDust/preloading-tricks/commit/45a06f26e5dc47e0acb8cb9d7b5b486826f28cbc) - implement on neoforge *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`c21e7fc`](https://github.com/SettingDust/preloading-tricks/commit/c21e7fc3fbaff0a79d3df24c3da2b11a7bbebf11) - can't inject new interface and method for loaded class *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`98bca78`](https://github.com/SettingDust/preloading-tricks/commit/98bca7816a49178c64a6894f0948bb1d0918cea6) - copier from template *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`58bc5a2`](https://github.com/SettingDust/preloading-tricks/commit/58bc5a22b395f6f83d47eddc48e7741102cf4e33) - rewrite the api & add fabric implementation back *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.2.3] - 2024-10-11
### :bug: Bug Fixes
- [`c3d4bbb`](https://github.com/SettingDust/preloading-tricks/commit/c3d4bbbb46001a2955169267f122bdcb9f34cc1e) - service loader load services as expected now *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.2.2] - 2024-10-07
### :bug: Bug Fixes
- [`c71a4e7`](https://github.com/SettingDust/preloading-tricks/commit/c71a4e7717cc4b9736f4a6320c87b124b5924ec3) - merge the metadata.json & fix the language provider name *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`589c07b`](https://github.com/SettingDust/preloading-tricks/commit/589c07b1b85734294f2ee6739381076c4c29d492) - the service loader crash when the last service failed to load *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`4610e27`](https://github.com/SettingDust/preloading-tricks/commit/4610e279862c1d77eca98cc44b9b25b6a07a62dc) - remove unused catalog *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.2.1] - 2024-09-16
### :bug: Bug Fixes
- [`58356dc`](https://github.com/SettingDust/preloading-tricks/commit/58356dc40a64b31ab38b251db156a4486fd434bd) - shadow the services *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.2.0] - 2024-09-16
### :sparkles: New Features
- [`185cfb7`](https://github.com/SettingDust/preloading-tricks/commit/185cfb78dcc829ee563ab4c8980f4db858f47d14) - add back the forge and use java 17 for developing *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`a99cb0c`](https://github.com/SettingDust/preloading-tricks/commit/a99cb0cc72d0d30bc389b407bc7e32d8856898c0) - support fabric loader 0.16+ *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`da11f3b`](https://github.com/SettingDust/preloading-tricks/commit/da11f3b521d43987b4e6dd964853461a098f6a42) - make project buildable *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`347f5e2`](https://github.com/SettingDust/preloading-tricks/commit/347f5e284293f5420e4e382d5c8ef356c04b9934) - rename forges' modules to shadow both correctly *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`3fde004`](https://github.com/SettingDust/preloading-tricks/commit/3fde00402870c3b15cf255ee125db06ba158e75e) - commit the neoforge modules *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`b1edb1e`](https://github.com/SettingDust/preloading-tricks/commit/b1edb1e942d56cf58e894d2f41925547e1a7ed40) - avoid include wrong dependencies from fml projects *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`23e31fc`](https://github.com/SettingDust/preloading-tricks/commit/23e31fc4c17bf29627c9d2df4683a2aa40ce1c2e) - accept library that is jvm 21 *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`a182df8`](https://github.com/SettingDust/preloading-tricks/commit/a182df879a59c7109390c4d7c974fdf3ca6ea66a) - use ModDevGradle for neoforge module *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`57f2848`](https://github.com/SettingDust/preloading-tricks/commit/57f284886a2365a5be758f6293755ec98414b7ae) - use ModDevGradle for the other neoforge modules *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`b9c0062`](https://github.com/SettingDust/preloading-tricks/commit/b9c00624141327ab92ef7c63d56443fdf80a5f2f) - cleanup code *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`4969754`](https://github.com/SettingDust/preloading-tricks/commit/4969754a224626b64eda18f135374b2e2c4cc6e9) - update fabric loom to 1.7 & gradle to 8.8 *(commit by [@SettingDust](https://github.com/SettingDust))*


## [1.1.0] - 2024-06-17
### :sparkles: New Features
- [`8b137ec`](https://github.com/SettingDust/preloading-tricks/commit/8b137ec3edf702505817d141635a0b7297f9c446) - target java 21 & use semver *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`aae69ee`](https://github.com/SettingDust/preloading-tricks/commit/aae69eef2d5513fb05dfe660707fa8c1726da02e) - **fabric**: use fabric loom for language adapter module *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`17d94e7`](https://github.com/SettingDust/preloading-tricks/commit/17d94e759f523cfefe8b98e7de992842e2214c58) - **fabric**: use fabric loom for fabric loader *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`cb8f841`](https://github.com/SettingDust/preloading-tricks/commit/cb8f841aa4c8f6b44ce8520676957e1f1cc71f79) - **fabric**: support quilt loader *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`25fafaf`](https://github.com/SettingDust/preloading-tricks/commit/25fafafd26aae8f71a8fa13edded7d910e5b44c1) - **neoforge**: port forge api and language loader to neoforge *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`10c9a2c`](https://github.com/SettingDust/preloading-tricks/commit/10c9a2c4e06a8733fd4e92f62c3de6abb148f3de) - complete the neoforge port *(commit by [@SettingDust](https://github.com/SettingDust))*

### :bug: Bug Fixes
- [`b63bd48`](https://github.com/SettingDust/preloading-tricks/commit/b63bd488496febf9c5e0381622e497bbc40a6142) - make jarJar task use shadowJar output *(commit by [@SettingDust](https://github.com/SettingDust))*

### :recycle: Refactors
- [`e27cfb5`](https://github.com/SettingDust/preloading-tricks/commit/e27cfb50f184ef4cc23928d181208a3c6831137d) - rename callbacks module to services *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`57e9094`](https://github.com/SettingDust/preloading-tricks/commit/57e909478350049bfada0d844f6136dabfef93e1) - rename forge package to neoforge *(commit by [@SettingDust](https://github.com/SettingDust))*

### :wrench: Chores
- [`fa9ec04`](https://github.com/SettingDust/preloading-tricks/commit/fa9ec040e756517004e255feccce6a12a21b135c) - bump gradle to 8.7 *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`c3eb4ca`](https://github.com/SettingDust/preloading-tricks/commit/c3eb4ca11fd34c65cf7ab82b230bdb40de99efd4) - cleanup code *(commit by [@SettingDust](https://github.com/SettingDust))*
- [`91b9c23`](https://github.com/SettingDust/preloading-tricks/commit/91b9c235f55416062738450675b4cd64f01f7a0b) - change the version and archive name to work with modrinth maven *(commit by [@SettingDust](https://github.com/SettingDust))*

[1.1.0]: https://github.com/SettingDust/preloading-tricks/compare/1.0.6...1.1.0
[1.2.0]: https://github.com/SettingDust/preloading-tricks/compare/1.1.0...1.2.0
[1.2.1]: https://github.com/SettingDust/preloading-tricks/compare/1.2.0...1.2.1
[1.2.2]: https://github.com/SettingDust/preloading-tricks/compare/1.2.1...1.2.2
[1.2.3]: https://github.com/SettingDust/preloading-tricks/compare/1.2.2...1.2.3
[2.0.0]: https://github.com/SettingDust/preloading-tricks/compare/1.2.3...2.0.0
[2.0.1]: https://github.com/SettingDust/preloading-tricks/compare/2.0.0...2.0.1
[2.1.0]: https://github.com/SettingDust/preloading-tricks/compare/2.0.1...2.1.0
[2.2.0]: https://github.com/SettingDust/preloading-tricks/compare/2.1.0...2.2.0
[2.2.1]: https://github.com/SettingDust/preloading-tricks/compare/2.2.0...2.2.1
[2.2.2]: https://github.com/SettingDust/preloading-tricks/compare/2.2.1...2.2.2
[2.3.0]: https://github.com/SettingDust/preloading-tricks/compare/2.2.2...2.3.0
[2.4.0]: https://github.com/SettingDust/preloading-tricks/compare/2.3.0...2.4.0
[2.4.1]: https://github.com/SettingDust/preloading-tricks/compare/2.4.0...2.4.1
[2.5.0]: https://github.com/SettingDust/preloading-tricks/compare/2.4.1...2.5.0
[2.5.1]: https://github.com/SettingDust/preloading-tricks/compare/2.5.0...2.5.1
[2.5.3]: https://github.com/SettingDust/preloading-tricks/compare/2.5.2...2.5.3
[2.5.4]: https://github.com/SettingDust/preloading-tricks/compare/2.5.3...2.5.4
[2.5.5]: https://github.com/SettingDust/preloading-tricks/compare/2.5.4...2.5.5
[2.5.6]: https://github.com/SettingDust/preloading-tricks/compare/2.5.5...2.5.6
[2.5.7]: https://github.com/SettingDust/preloading-tricks/compare/2.5.6...2.5.7
[2.5.9]: https://github.com/SettingDust/preloading-tricks/compare/2.5.8...2.5.9
[2.5.10]: https://github.com/SettingDust/preloading-tricks/compare/2.5.9...2.5.10
[2.6.0]: https://github.com/SettingDust/preloading-tricks/compare/2.5.10...2.6.0
[2.6.1]: https://github.com/SettingDust/preloading-tricks/compare/2.6.0...2.6.1
[2.7.0]: https://github.com/SettingDust/preloading-tricks/compare/2.6.1...2.7.0
[2.7.1]: https://github.com/SettingDust/preloading-tricks/compare/2.7.0...2.7.1
[2.7.2]: https://github.com/SettingDust/preloading-tricks/compare/2.7.1...2.7.2
[2.7.3]: https://github.com/SettingDust/preloading-tricks/compare/2.7.2...2.7.3
[2.7.4]: https://github.com/SettingDust/preloading-tricks/compare/2.7.3...2.7.4
[2.7.5]: https://github.com/SettingDust/preloading-tricks/compare/2.7.4...2.7.5
[3.0.0]: https://github.com/SettingDust/preloading-tricks/compare/2.7.5...3.0.0
[3.1.0]: https://github.com/SettingDust/preloading-tricks/compare/3.0.0...3.1.0
[3.2.0]: https://github.com/SettingDust/preloading-tricks/compare/3.1.2...3.2.0
[3.2.1]: https://github.com/SettingDust/preloading-tricks/compare/3.2.0...3.2.1
[3.2.2]: https://github.com/SettingDust/preloading-tricks/compare/3.2.1...3.2.2
[3.2.3]: https://github.com/SettingDust/preloading-tricks/compare/3.2.2...3.2.3
[3.3.0]: https://github.com/SettingDust/preloading-tricks/compare/3.2.3...3.3.0
[3.3.1]: https://github.com/SettingDust/preloading-tricks/compare/3.3.0...3.3.1
[3.3.2]: https://github.com/SettingDust/preloading-tricks/compare/3.3.1...3.3.2
[3.3.3]: https://github.com/SettingDust/preloading-tricks/compare/3.3.2...3.3.3
[3.4.0]: https://github.com/SettingDust/preloading-tricks/compare/3.3.5...3.4.0
[3.4.1]: https://github.com/SettingDust/preloading-tricks/compare/3.4.0...3.4.1
[3.4.2]: https://github.com/SettingDust/preloading-tricks/compare/3.4.1...3.4.2
[3.4.4]: https://github.com/SettingDust/preloading-tricks/compare/3.4.3...3.4.4
[3.4.5]: https://github.com/SettingDust/preloading-tricks/compare/3.4.4...3.4.5
[3.4.6]: https://github.com/SettingDust/preloading-tricks/compare/3.4.5...3.4.6
[3.5.0]: https://github.com/SettingDust/preloading-tricks/compare/3.4.6...3.5.0
[3.5.1]: https://github.com/SettingDust/preloading-tricks/compare/3.5.0...3.5.1
[3.5.2]: https://github.com/SettingDust/preloading-tricks/compare/3.5.1...3.5.2
[3.5.3]: https://github.com/SettingDust/preloading-tricks/compare/3.5.2...3.5.3
[3.5.5]: https://github.com/SettingDust/preloading-tricks/compare/3.5.3...3.5.5
[3.5.6]: https://github.com/SettingDust/preloading-tricks/compare/3.5.5...3.5.6
[3.5.7]: https://github.com/SettingDust/preloading-tricks/compare/3.5.6...3.5.7
[3.5.8]: https://github.com/SettingDust/preloading-tricks/compare/3.5.7...3.5.8
[3.5.9]: https://github.com/SettingDust/preloading-tricks/compare/3.5.8...3.5.9
[3.5.11]: https://github.com/SettingDust/preloading-tricks/compare/3.5.10...3.5.11
[3.5.12]: https://github.com/SettingDust/preloading-tricks/compare/3.5.11...3.5.12
[3.5.14]: https://github.com/SettingDust/preloading-tricks/compare/3.5.13...3.5.14
[3.5.15]: https://github.com/SettingDust/preloading-tricks/compare/3.5.14...3.5.15
[3.6.0]: https://github.com/SettingDust/preloading-tricks/compare/3.5.15...3.6.0
[3.6.2]: https://github.com/SettingDust/preloading-tricks/compare/3.6.1...3.6.2
[3.6.3]: https://github.com/SettingDust/preloading-tricks/compare/3.6.2...3.6.3
[3.7.0]: https://github.com/SettingDust/preloading-tricks/compare/3.6.3...3.7.0
[3.7.1]: https://github.com/SettingDust/preloading-tricks/compare/3.7.0...3.7.1
[3.7.3]: https://github.com/SettingDust/preloading-tricks/compare/3.7.2...3.7.3
[3.8.0]: https://github.com/SettingDust/preloading-tricks/compare/3.7.4...3.8.0
[3.8.2]: https://github.com/SettingDust/preloading-tricks/compare/3.8.1...3.8.2
[4.0.0]: https://github.com/SettingDust/preloading-tricks/compare/3.9.0...4.0.0
[4.0.1]: https://github.com/SettingDust/preloading-tricks/compare/4.0.0...4.0.1
