package tz.go.uaa.application.config.graphQL;

import graphql.GraphQL;
import graphql.analysis.MaxQueryComplexityInstrumentation;
import graphql.analysis.MaxQueryDepthInstrumentation;
import graphql.execution.instrumentation.ChainedInstrumentation;
import graphql.execution.instrumentation.Instrumentation;
import graphql.execution.instrumentation.tracing.TracingInstrumentation;
import graphql.schema.GraphQLSchema;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class GraphQLConfiguration {

    private final GraphQLProperties graphQLProps;
    private final GraphQLSchema graphQLSchema;

    @Bean
    public IntrospectionRestrictionInstrumentation introspectionRestrictionInstrumentation() {
        return new IntrospectionRestrictionInstrumentation(graphQLProps);
    }

    @Bean
    public MaxQueryDepthInstrumentation depthInstrumentation() {
        return new MaxQueryDepthInstrumentation(graphQLProps.getQueryMutation().getMaxDepth());
    }

    @Bean
    public MaxQueryComplexityInstrumentation queryComplexityInstrumentation() {
        return new MaxQueryComplexityInstrumentation(graphQLProps.getQueryMutation().getMaxComplexity());
    }

    @Bean
    public GraphQL graphQL(IntrospectionRestrictionInstrumentation introspectionInstrumentation,
                           MaxQueryDepthInstrumentation depthInstrumentation,
                           MaxQueryComplexityInstrumentation queryComplexityInstrumentation) {

        // Chain them in execution order
        List<Instrumentation> instrumentation = Arrays.asList(
                depthInstrumentation,
                queryComplexityInstrumentation,
                introspectionInstrumentation,
                new TracingInstrumentation()    // index 1 — adds tracing extensions
                // timeoutInstrumentation() // 4.Query Execution Timeout
        );

        return GraphQL.newGraphQL(graphQLSchema)
                .instrumentation(new ChainedInstrumentation(instrumentation))
                .build();
    }

}
