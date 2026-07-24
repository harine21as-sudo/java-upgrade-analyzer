package com.analyzer.ai;

import java.util.HashMap;
import java.util.Map;

public class RuleRepository {

    private static final Map<String, RuleMetadata> RULES = new HashMap<>();

    static {

        RULES.put("JAXWS_REMOVED", new RuleMetadata(
                "JAX-WS (javax.xml.ws / javax.jws) was removed from the JDK starting with Java 11.",
                "Applications using JAX-WS annotations or classes may fail to compile or run.",
                "Add a standalone JAX-WS dependency to the project build."
        ));

        RULES.put("JAF_REMOVED", new RuleMetadata(
                "The Java Activation Framework (javax.activation) was removed from the JDK starting with Java 11.",
                "Code relying on DataHandler or related classes may fail to compile or run.",
                "Add the jakarta.activation dependency to the project build."
        ));

        RULES.put("CORBA_REMOVED", new RuleMetadata(
                "CORBA (the java.corba module) was removed from the JDK starting with Java 11.",
                "Applications using org.omg CORBA classes may fail to compile or run.",
                "Add a third-party CORBA implementation dependency if CORBA support is still required."
        ));

        RULES.put("SUN_MISC_INTERNAL_API", new RuleMetadata(
                "sun.misc / sun.reflect are unsupported internal JDK APIs that were restricted or removed starting Java 9.",
                "Code using these internal APIs may fail to compile or throw errors at runtime.",
                "Replace with a supported public API, such as java.util.Base64 in place of sun.misc.BASE64Encoder/Decoder."
        ));

        RULES.put("THREAD_UNSAFE_METHOD", new RuleMetadata(
                "Thread.stop() and Thread.destroy() were removed in Java 11 because they can leave shared objects in an inconsistent state.",
                "Code calling these methods will fail to compile.",
                "Use a cooperative cancellation flag or Thread.interrupt() instead of forcibly stopping threads."
        ));

        RULES.put("DEPRECATED_BOXED_CONSTRUCTOR", new RuleMetadata(
                "Boxed-type constructors such as new Integer(...) were deprecated starting Java 9.",
                "Code still compiles in Java 11, but generates deprecation warnings and may fail in future versions.",
                "Use the type's valueOf(...) method or plain autoboxing instead."
        ));

        RULES.put("SECURITY_MANAGER_METHOD_REMOVED", new RuleMetadata(
                "Several SecurityManager methods, including checkTopLevelWindow(), were removed in Java 11.",
                "Code calling these methods will fail to compile.",
                "Review whether SecurityManager-based access control is still required and migrate to a supported alternative."
        ));

        RULES.put("APPLE_API_REMOVED", new RuleMetadata(
                "macOS-specific com.apple.* / apple.* APIs were removed or made inaccessible starting Java 9/11.",
                "Code using these APIs may fail to compile or run on newer JDKs.",
                "Use java.awt.Desktop for cross-platform equivalents where possible."
        ));

        RULES.put("NASHORN_DEPRECATED", new RuleMetadata(
                "The Nashorn JavaScript engine (jdk.nashorn.*) is deprecated as of Java 11.",
                "Not a hard failure yet in Java 11, but Nashorn was removed entirely in later Java versions.",
                "Review whether JavaScript execution is still required and plan a supported replacement."
        ));

        RULES.put("FINALIZE_DEPRECATED", new RuleMetadata(
                "Overriding Object.finalize() is deprecated since Java 9 due to unpredictable garbage-collection timing.",
                "Code still compiles in Java 11, but finalize() is unreliable and scheduled for future removal.",
                "Use try-with-resources or java.lang.ref.Cleaner instead."
        ));

        RULES.put("JTA_REMOVED", new RuleMetadata(
                "The JDK-bundled javax.transaction subset was removed from the JDK starting Java 11.",
                "Direct JDK imports of javax.transaction classes will fail to compile.",
                "Add the jakarta.transaction dependency if this is a direct JDK import rather than one from a library."
        ));

        RULES.put(
                "JAXB_REMOVED",
                new RuleMetadata(

                        "JAXB (javax.xml.bind) was removed from the JDK starting with Java 11.",

                        "Applications using JAXB classes may fail to compile or run unless JAXB is added as an external dependency.",

                        "Add the appropriate JAXB dependency to the project build. If the project is migrating to Jakarta EE, consider migrating to Jakarta XML Binding."
                )
        );

        RULES.put(
                "NASHORN_ENGINE_LOOKUP",
                new RuleMetadata(

                        "This code requests the JavaScript ScriptEngine, which typically resolves to the Nashorn engine.",

                        "Nashorn is deprecated in Java 11. Existing usages should be reviewed during migration.",

                        "Review whether JavaScript execution is still required. If it is, evaluate a supported JavaScript engine or another suitable implementation."
                )
        );

    }

    public static RuleMetadata get(String ruleId) {
        return RULES.getOrDefault(ruleId, new RuleMetadata(
                "No detailed metadata is available for this rule yet.",
                "Impact should be manually reviewed.",
                "Manually review this code against the Java 8 to 11 migration guide."
        ));
    }

}