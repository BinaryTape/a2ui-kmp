package ai.littlepress.a2ui.integration

import androidx.a2ui.model.catalog.A2uiFunctionDefinition
import androidx.a2ui.model.protocol.A2uiDataPath
import androidx.a2ui.model.protocol.A2uiExecutionContext

/** For functions that do not use their execution context, such as openUrl. */
internal object NoExecutionContext : A2uiExecutionContext {
    override val dataPath: A2uiDataPath = A2uiDataPath("/")

    override fun evaluatePayload(payload: Any?): Any? = error("not used")

    override fun executeFunction(name: String, args: Map<String, Any>): Any? = error("not used")

    override fun <T : Any> getOrCreateFunctionScopedCache(functionDefinition: A2uiFunctionDefinition, factory: () -> T): T =
        error("not used")

    override fun resolveValue(path: A2uiDataPath): Any? = error("not used")
}
