package external;

import net.lenni0451.classtransform.annotations.CInline;
import net.lenni0451.classtransform.annotations.CTarget;
import net.lenni0451.classtransform.annotations.CTransformer;
import net.lenni0451.classtransform.annotations.injection.CInject;

@CTransformer(name = "external.Locator")
public class LocatorTransformer {
    @CInline
    @CInject(method = "findCandidates", target = @CTarget("HEAD"))
    private void checkTransform() {
        if (System.setProperty("preloading.test.transform", "1") != null) {
            throw new AssertionError("Repeated external locator transformation");
        }
    }
}
