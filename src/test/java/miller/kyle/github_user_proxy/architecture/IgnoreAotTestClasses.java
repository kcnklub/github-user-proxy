package miller.kyle.github_user_proxy.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;

/**
 * ArchUnit ImportOption that excludes Spring AOT-generated test context classes.
 * These live under /aotTest/ in the build directory and are not covered by
 * ImportOption.DoNotIncludeTests, which only filters /test/ and /test-classes/.
 */
class IgnoreAotTestClasses implements ImportOption {

    @Override
    public boolean includes(Location location) {
        return !location.contains("/aotTest/");
    }
}
