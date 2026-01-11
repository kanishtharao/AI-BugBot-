package org.aijava.infra.bot.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import org.aijava.infra.bot.util.Patterns;

public class RepositoryConfig {

	public JiraConfig jira;

	public Develocity develocity;

	public LicenseAgreement licenseAgreement;

	public TaskList pullRequestTasks;

	public BranchLabel branches;

	public PrSizeConfig prSize;

	public CodeQualityConfig codeQuality;

	public AutoReviewersConfig autoReviewers;

	public static class JiraConfig {
		private Optional<Pattern> issueKeyPattern = Optional.empty();

		private Optional<Boolean> insertLinksInPullRequests = Optional.empty();
		private Integer issueLinksLimit = 3;

		private List<IgnoreConfiguration> ignore = Collections.emptyList();

		private List<String> ignoreFiles = Collections.emptyList();

		public void setProjectKey(String key) {
			issueKeyPattern = Optional.of( Patterns.compile( key + "-\\d+" ) );
		}

		public Optional<Pattern> getIssueKeyPattern() {
			return issueKeyPattern;
		}

		public void setInsertLinksInPullRequests(boolean insertLinksInPullRequests) {
			this.insertLinksInPullRequests = Optional.of( insertLinksInPullRequests );
		}

		public Optional<Boolean> getInsertLinksInPullRequests() {
			return insertLinksInPullRequests;
		}

		public Integer getIssueLinksLimit() {
			return issueLinksLimit;
		}

		public void setIssueLinksLimit(Integer issueLinksLimit) {
			this.issueLinksLimit = issueLinksLimit;
		}

		public List<IgnoreConfiguration> getIgnore() {
			return ignore;
		}

		public void setIgnore(List<IgnoreConfiguration> ignore) {
			this.ignore = ignore;
		}

		public List<String> getIgnoreFiles() {
			return ignoreFiles;
		}

		public void setIgnoreFiles(List<String> ignoreFiles) {
			this.ignoreFiles = ignoreFiles;
		}
	}

	public static class IgnoreConfiguration {

		private String user;
		private Pattern titlePattern;
		private Optional<GitHubTeam> team = Optional.empty();

		public String getUser() {
			return user;
		}

		public void setUser(String user) {
			this.user = user;
		}

		public Pattern getTitlePattern() {
			return titlePattern;
		}

		public void setTitlePattern(String titlePattern) {
			this.titlePattern = Patterns.compile( titlePattern );
		}

		public Optional<GitHubTeam> getTeam() {
			return team;
		}

		public void setTeam(GitHubTeam team) {
			this.team = Optional.of( team );
		}

		public static class GitHubTeam {
			private String name;
			private String organization;

			public String getName() {
				return name;
			}

			public void setName(String name) {
				this.name = name;
			}

			public String getOrganization() {
				return organization;
			}

			public void setOrganization(String organization) {
				this.organization = organization;
			}
		}
	}

	public static class Develocity {
		public BuildScan buildScan;

		public static class BuildScan {

			public boolean addCheck = false;

			public List<ColumnRule> tags = new ArrayList<>();

			public BuildScan() {
			}

			public BuildScan(boolean addCheck, List<ColumnRule> tags) {
				this.addCheck = addCheck;
				this.tags = tags;
			}
		}

		public static class ColumnRule {
			public String column;
			private Pattern pattern;
			public Optional<String> replacement = Optional.empty();

			public ColumnRule() {
			}

			public ColumnRule(String column, Pattern pattern, Optional<String> replacement) {
				this.column = column;
				this.pattern = pattern;
				this.replacement = replacement;
			}

			public Pattern getPattern() {
				return pattern;
			}

			public void setPattern(String pattern) {
				this.pattern = Patterns.compile( pattern );
			}
		}
	}

	public static class LicenseAgreement {
		private Optional<Boolean> enabled = Optional.empty();
		private Pattern pullRequestTemplatePattern = Patterns.compile( ".+([-]{22}.+[-]{22}).++" );
		private List<IgnoreConfiguration> ignore = Collections.emptyList();

		public Optional<Boolean> getEnabled() {
			return enabled;
		}

		public void setEnabled(Boolean enabled) {
			this.enabled = Optional.of( enabled );
		}

		public Pattern getPullRequestTemplatePattern() {
			return pullRequestTemplatePattern;
		}

		public void setPullRequestTemplatePattern(String pullRequestTemplatePattern) {
			this.pullRequestTemplatePattern = Patterns.compile( pullRequestTemplatePattern );
		}

		public List<IgnoreConfiguration> getIgnore() {
			return ignore;
		}

		public void setIgnore(List<IgnoreConfiguration> ignore) {
			this.ignore = ignore;
		}
	}

	public static class TaskList {
		private static final String DEFAULT_TASKS_CATEGORY = "default";
		private Optional<Boolean> enabled = Optional.empty();
		private Map<String, List<String>> tasks = new HashMap<>();
		private List<IgnoreConfiguration> ignore = Collections.emptyList();

		public Optional<Boolean> getEnabled() {
			return enabled;
		}

		public void setEnabled(Boolean enabled) {
			this.enabled = Optional.of( enabled );
		}

		public Map<String, List<String>> getTasks() {
			return tasks;
		}

		public void setTasks(Map<String, List<String>> tasks) {
			this.tasks = tasks;
		}

		public List<String> defaultTasks() {
			return tasks.getOrDefault( DEFAULT_TASKS_CATEGORY, List.of() );
		}

		public List<IgnoreConfiguration> getIgnore() {
			return ignore;
		}

		public void setIgnore(List<IgnoreConfiguration> ignore) {
			this.ignore = ignore;
		}
	}

	public static class BranchLabel {
		private Optional<Boolean> enabled = Optional.empty();
		private List<IgnoreConfiguration> ignore = Collections.emptyList();
		private Optional<String> label = Optional.empty();
		private Optional<String> titlePrefix = Optional.empty();

		public Optional<Boolean> getEnabled() {
			return enabled;
		}

		public void setEnabled(Boolean enabled) {
			this.enabled = Optional.of( enabled );
		}

		public List<IgnoreConfiguration> getIgnore() {
			return ignore;
		}

		public void setIgnore(List<IgnoreConfiguration> ignore) {
			this.ignore = ignore;
		}

		public Optional<String> getLabel() {
			return label;
		}

		public void setLabel(String label) {
			this.label = Optional.of( label );
		}

		public Optional<String> getTitlePrefix() {
			return titlePrefix;
		}

		public void setTitlePrefix(String titlePrefix) {
			this.titlePrefix = Optional.of( titlePrefix );
		}
	}

	public static class PrSizeConfig {
		private Optional<Boolean> enabled = Optional.empty();
		private Integer maxAdditions = 1000;
		private Integer maxDeletions = 500;
		private Integer maxFiles = 50;
		private Double warningThreshold = 0.8;
		private List<IgnoreConfiguration> ignore = Collections.emptyList();

		public Optional<Boolean> getEnabled() {
			return enabled;
		}

		public void setEnabled(Boolean enabled) {
			this.enabled = Optional.of( enabled );
		}

		public Integer getMaxAdditions() {
			return maxAdditions;
		}

		public void setMaxAdditions(Integer maxAdditions) {
			this.maxAdditions = maxAdditions;
		}

		public Integer getMaxDeletions() {
			return maxDeletions;
		}

		public void setMaxDeletions(Integer maxDeletions) {
			this.maxDeletions = maxDeletions;
		}

		public Integer getMaxFiles() {
			return maxFiles;
		}

		public void setMaxFiles(Integer maxFiles) {
			this.maxFiles = maxFiles;
		}

		public Double getWarningThreshold() {
			return warningThreshold;
		}

		public void setWarningThreshold(Double warningThreshold) {
			this.warningThreshold = warningThreshold;
		}

		public List<IgnoreConfiguration> getIgnore() {
			return ignore;
		}

		public void setIgnore(List<IgnoreConfiguration> ignore) {
			this.ignore = ignore;
		}
	}

	public static class CodeQualityConfig {
		private Optional<Boolean> enabled = Optional.empty();
		private Boolean checkTodos = true;
		private Boolean checkFixmes = true;
		private List<String> todoPatterns = List.of( "TODO", "FIXME", "XXX" );
		private List<String> ignorePatterns = Collections.emptyList();
		private List<IgnoreConfiguration> ignore = Collections.emptyList();

		public Optional<Boolean> getEnabled() {
			return enabled;
		}

		public void setEnabled(Boolean enabled) {
			this.enabled = Optional.of( enabled );
		}

		public Boolean getCheckTodos() {
			return checkTodos;
		}

		public void setCheckTodos(Boolean checkTodos) {
			this.checkTodos = checkTodos;
		}

		public Boolean getCheckFixmes() {
			return checkFixmes;
		}

		public void setCheckFixmes(Boolean checkFixmes) {
			this.checkFixmes = checkFixmes;
		}

		public List<String> getTodoPatterns() {
			return todoPatterns;
		}

		public void setTodoPatterns(List<String> todoPatterns) {
			this.todoPatterns = todoPatterns;
		}

		public List<String> getIgnorePatterns() {
			return ignorePatterns;
		}

		public void setIgnorePatterns(List<String> ignorePatterns) {
			this.ignorePatterns = ignorePatterns;
		}

		public List<IgnoreConfiguration> getIgnore() {
			return ignore;
		}

		public void setIgnore(List<IgnoreConfiguration> ignore) {
			this.ignore = ignore;
		}
	}

	public static class AutoReviewersConfig {
		private Optional<Boolean> enabled = Optional.empty();
		private List<ReviewerRule> rules = Collections.emptyList();

		public Optional<Boolean> getEnabled() {
			return enabled;
		}

		public void setEnabled(Boolean enabled) {
			this.enabled = Optional.of( enabled );
		}

		public List<ReviewerRule> getRules() {
			return rules;
		}

		public void setRules(List<ReviewerRule> rules) {
			this.rules = rules;
		}

		public static class ReviewerRule {
			private List<String> paths = Collections.emptyList();
			private List<String> reviewers = Collections.emptyList();
			private Integer required = 1;
			private Boolean notify = true;

			public List<String> getPaths() {
				return paths;
			}

			public void setPaths(List<String> paths) {
				this.paths = paths;
			}

			public List<String> getReviewers() {
				return reviewers;
			}

			public void setReviewers(List<String> reviewers) {
				this.reviewers = reviewers;
			}

			public Integer getRequired() {
				return required;
			}

			public void setRequired(Integer required) {
				this.required = required;
			}

			public Boolean getNotify() {
				return notify;
			}

			public void setNotify(Boolean notify) {
				this.notify = notify;
			}
		}
	}
}
