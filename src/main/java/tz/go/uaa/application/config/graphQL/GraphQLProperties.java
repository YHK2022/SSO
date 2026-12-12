package tz.go.uaa.application.config.graphQL;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@ConfigurationProperties(prefix = "custom.graphql")
@Getter
@Setter
public class GraphQLProperties {

	private QueryMutation queryMutation = new QueryMutation();
	private Introspection introspection = new Introspection();
	private Execution execution = new Execution();

	@Getter
	@Setter
	public static class QueryMutation {
		private int maxDepth = 20;
		private int maxComplexity = 100;
	}

	@Getter
	@Setter
	public static class Introspection {
		private boolean enabled = false;
	}

	@Getter
	@Setter
	public static class Execution {
		private Duration timeout =  Duration.ofSeconds(60);
	}
}
