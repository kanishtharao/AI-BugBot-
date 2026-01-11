package org.aijava.infra.bot;

import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import org.aijava.infra.bot.config.DeploymentConfig;

import org.jboss.logging.Logger;

import io.quarkus.runtime.StartupEvent;

public class AiJavaGitHubBot {

	private static final Logger LOG = Logger.getLogger( AiJavaGitHubBot.class );

	@Inject
	DeploymentConfig deploymentConfig;

	void init(@Observes StartupEvent startupEvent) {
		if ( deploymentConfig.isDryRun() ) {
			LOG.warn( "››› AI Java GitHub Bot running in dry-run mode" );
		}
	}
}
