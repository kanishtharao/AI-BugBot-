package org.aijava.infra.bot;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.inject.Inject;

import org.aijava.infra.bot.config.DeploymentConfig;
import org.aijava.infra.bot.config.RepositoryConfig;

import com.hrakaroo.glob.GlobPattern;
import com.hrakaroo.glob.MatchingEngine;

import org.jboss.logging.Logger;

import io.quarkiverse.githubapp.ConfigFile;
import io.quarkiverse.githubapp.event.PullRequest;
import org.kohsuke.github.GHEventPayload;
import org.kohsuke.github.GHFile;
import org.kohsuke.github.GHIssueState;
import org.kohsuke.github.GHPullRequest;
import org.kohsuke.github.GHRepository;
import org.kohsuke.github.GHTeam;
import org.kohsuke.github.GHUser;
import org.kohsuke.github.GitHub;

public class AutoAssignReviewers {

	private static final Logger LOG = Logger.getLogger( AutoAssignReviewers.class );

	@Inject
	DeploymentConfig deploymentConfig;

	void pullRequestChanged(
			@PullRequest.Opened @PullRequest.Reopened @PullRequest.Synchronize
			GHEventPayload.PullRequest payload,
			@ConfigFile( "ai-java-github-bot.yml" ) RepositoryConfig repositoryConfig,
			GitHub gitHub) throws IOException {
		autoAssignReviewers( payload.getRepository(), repositoryConfig, payload.getPullRequest(), gitHub );
	}

	private void autoAssignReviewers(
			GHRepository repository,
			RepositoryConfig repositoryConfig,
			GHPullRequest pullRequest,
			GitHub gitHub) throws IOException {
		if ( repositoryConfig == null || repositoryConfig.autoReviewers == null
				|| repositoryConfig.autoReviewers.getEnabled().isEmpty()
				|| !repositoryConfig.autoReviewers.getEnabled().get() ) {
			return;
		}

		if ( !shouldCheck( repository, pullRequest ) ) {
			return;
		}

		Set<String> reviewersToAssign = new HashSet<>();
		List<String> reviewersToNotify = new ArrayList<>();

		for ( RepositoryConfig.AutoReviewersConfig.ReviewerRule rule : repositoryConfig.autoReviewers.getRules() ) {
			List<MatchingEngine> pathMatchers = new ArrayList<>();
			for ( String pattern : rule.getPaths() ) {
				try {
					pathMatchers.add( GlobPattern.compile( pattern ) );
					// Also add recursive pattern
					pathMatchers.add( GlobPattern.compile( pattern + ( pattern.endsWith( "/" ) ? "*" : "/*" ) ) );
				}
				catch (Exception e) {
					LOG.warnf( "Failed to compile glob pattern: %s", pattern );
				}
			}

			boolean matches = false;
			for ( GHFile file : pullRequest.listFiles() ) {
				for ( MatchingEngine matcher : pathMatchers ) {
					if ( matcher.matches( file.getFileName() ) ) {
						matches = true;
						break;
					}
				}
				if ( matches ) {
					break;
				}
			}

			if ( matches ) {
				for ( String reviewer : rule.getReviewers() ) {
					if ( reviewer.startsWith( "@" ) ) {
						// Team mention
						reviewersToNotify.add( reviewer );
					}
					else {
						// Individual reviewer
						reviewersToAssign.add( reviewer );
					}
				}
			}
		}

		if ( !reviewersToAssign.isEmpty() || !reviewersToNotify.isEmpty() ) {
			if ( !deploymentConfig.isDryRun() ) {
				if ( !reviewersToAssign.isEmpty() ) {
					List<GHUser> users = new ArrayList<>();
					for ( String reviewer : reviewersToAssign ) {
						try {
							GHUser user = gitHub.getUser( reviewer );
							users.add( user );
						}
						catch (IOException e) {
							LOG.warnf( "Failed to find reviewer: %s", reviewer );
						}
					}
					if ( !users.isEmpty() ) {
						pullRequest.requestReviewers( users );
					}
				}

				if ( !reviewersToNotify.isEmpty() ) {
					String comment = "📋 **Auto-assigned reviewers**:\n\n";
					for ( String reviewer : reviewersToNotify ) {
						comment += "- " + reviewer + "\n";
					}
					comment += "\n_Please review this pull request._";
					pullRequest.comment( comment );
				}
			}
			else {
				LOG.info( "Pull request #" + pullRequest.getNumber()
						+ " - Would assign reviewers: " + reviewersToAssign
						+ ", notify: " + reviewersToNotify );
			}
		}
	}

	private boolean shouldCheck(GHRepository repository, GHPullRequest pullRequest) {
		return !GHIssueState.CLOSED.equals( pullRequest.getState() )
				&& repository.getId() == pullRequest.getBase().getRepository().getId();
	}
}

