package tz.go.uaa.application.config.graphQL;

import graphql.ExecutionInput;
import graphql.ExecutionResult;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.execution.instrumentation.InstrumentationContext;
import graphql.execution.instrumentation.InstrumentationState;
import graphql.execution.instrumentation.SimpleInstrumentationContext;
import graphql.execution.instrumentation.SimplePerformantInstrumentation;
import graphql.execution.instrumentation.parameters.InstrumentationExecutionParameters;
import graphql.introspection.Introspection;
import graphql.language.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
@Configuration
@Slf4j
public class IntrospectionRestrictionInstrumentation extends SimplePerformantInstrumentation {

	private final GraphQLProperties graphQLProps;

	// JVM-wide kill switch
	// beginExecution() is the very first hook graphql-java calls.
	@Override
	public @Nullable InstrumentationContext<ExecutionResult> beginExecution(
			InstrumentationExecutionParameters parameters,
			InstrumentationState state) {

        // Disables introspection globally at the graphql-java engine level.
        // graphql-java 25: Introspection.enabledJvmWide(boolean)
        Introspection.enabledJvmWide(graphQLProps.getIntrospection().isEnabled());
		return SimpleInstrumentationContext.noOp();
	}

	// ─────────────────────────────────────────────────────────────────────────
	// field-level strip — rewrite the query document
	//
	// graphql-java 25 checks GraphQLContext for Introspection.INTROSPECTION_DISABLED
	// during query execution. Setting it to Boolean.TRUE on the context disables
	// introspection for that specific request only.
	//
	// instrumentExecutionInput() lets us modify the ExecutionInput — including
	// its GraphQLContext — before execution begins.
	// ─────────────────────────────────────────────────────────────────────────

	@Override
	public ExecutionInput instrumentExecutionInput(
			ExecutionInput executionInput,
			InstrumentationExecutionParameters parameters,
			InstrumentationState state) {

		// Approach C: field-level strip — rewrite the query document
		if (!graphQLProps.getIntrospection().isEnabled() && isIntrospectionQuery(executionInput.getQuery())) {
			String stripped = stripIntrospectionFields(executionInput.getQuery());
			if (stripped == null || stripped.isBlank()) {
				// Nothing left after stripping — let graphql-java handle gracefully
				log.warn("[Introspection] Strip-fields: entire query was introspection; substituting empty selection.");
				return executionInput.transform(b -> b.query("{ __typename }"));
			}
			log.debug("[Introspection] Strip-fields: rewrote query, removed introspection selections");
			return executionInput.transform(b -> b.query(stripped));
		}

		return executionInput;
	}

	// ─────────────────────────────────────────────────────────────────────────
	// Scrub the result as a safety net
	//
	// instrumentExecutionResult() is called after execution completes.
	// Even if __schema somehow slipped through, we can wipe the data here.
	// ─────────────────────────────────────────────────────────────────────────

	@Override
	public CompletableFuture<ExecutionResult> instrumentExecutionResult(
			ExecutionResult executionResult,
			InstrumentationExecutionParameters parameters,
			InstrumentationState state) {

		if (!graphQLProps.getIntrospection().isEnabled() && containsIntrospectionData(executionResult)) {
			log.warn("[Introspection] Result scrub: removing introspection data from response");

			GraphQLError error = GraphqlErrorBuilder.newError()
					.message("Introspection is not allowed")
					.build();

			ExecutionResult sanitised = ExecutionResult.newExecutionResult()
					.data(null)
					.addError(error)
					.build();

			return CompletableFuture.completedFuture(sanitised);
		}

		return CompletableFuture.completedFuture(executionResult);
	}

	/**
	 * Quick heuristic: does the query string reference __schema or __type?
	 * This is fast and avoids a full AST parse just for the guard.
	 */
	private boolean isIntrospectionQuery(String query) {
		if (query == null || query.isBlank()) return false;
		String q = query.toLowerCase();
		return q.contains("__schema") || q.contains("__type");
	}

	/**
	 * Checks whether the execution result data map contains introspection keys.
	 */
	private boolean containsIntrospectionData(ExecutionResult result) {
		if (result.getData() instanceof Map<?, ?> dataMap) {
			return dataMap.containsKey("__schema") || dataMap.containsKey("__type");
		}
		return false;
	}

	/**
	 * Parses the query AST and removes any top-level selection that is
	 * __schema or __type, returning the rewritten query as a string.
	 * Returns null if nothing is left after stripping.
	 *
	 * This approach uses graphql-java's own AstPrinter so the output
	 * is always valid GraphQL syntax.
	 */
	private @Nullable String stripIntrospectionFields(String query) {
		try {
			Document doc = new graphql.parser.Parser().parseDocument(query);

			List<Definition> cleaned = doc.getDefinitions().stream()
					.map(def -> {
						if (!(def instanceof OperationDefinition op)) return def;

						SelectionSet original = op.getSelectionSet();
						if (original == null) return def;

						List<Selection> filteredSelections = original.getSelections().stream()
								.filter(sel -> {
									if (sel instanceof Field f) {
										String name = f.getName();
										return !name.equals("__schema") && !name.equals("__type");
									}
									return true; // keep non-Field selections (fragments, etc.)
								})
								.toList();

						if (filteredSelections.isEmpty()) return null; // whole op was introspection

						SelectionSet newSet = SelectionSet.newSelectionSet()
								.selections(filteredSelections)
								.build();

						return op.transform(b -> b.selectionSet(newSet));
					})
					.filter(Objects::nonNull)
					.toList();

			if (cleaned.isEmpty()) return null;

			Document newDoc = doc.transform(b -> b.definitions(cleaned));
			return AstPrinter.printAst(newDoc);

		} catch (Exception e) {
			log.error("[Introspection] Failed to parse/strip query AST", e);
			return query; // return original on parse failure — be conservative
		}
	}
}