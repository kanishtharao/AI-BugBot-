# AI Java GitHub Bot 🤖

An intelligent GitHub bot powered by Quarkus that automates pull request reviews, enforces contribution guidelines, and enhances developer workflows for AI Java projects.

[![Quarkus](https://img.shields.io/badge/Powered%20by-Quarkus-4695EB?style=flat-square&logo=quarkus)](https://quarkus.io/)
[![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=java)](https://openjdk.org/)

## 🚀 Features

### Core Features

#### 📋 Pull Request Validation
Comprehensive checks to ensure pull requests meet quality standards:
- **Title validation**: Ensures PR titles are descriptive (minimum 2 words, no trailing ellipsis)
- **JIRA integration**: Validates that commit messages and PR descriptions reference JIRA tickets
- **Commit message format**: Enforces consistent commit message patterns
- **License agreement**: Verifies license agreement text is included in PR descriptions
- **Task completion**: Tracks and validates required tasks are completed before merge

#### 🔗 JIRA Link Management
- Automatically inserts JIRA issue links into PR descriptions
- Configurable link limits to prevent clutter
- Smart detection of existing links to avoid duplicates

#### 📊 Develocity Build Scan Integration
- Automatically extracts and displays build scans from CI/CD pipelines
- Groups build scans by tags (OS, Java version, backend, etc.)
- Provides direct links to build failures, tests, and console logs

#### 🏷️ Branch Labeling
- Automatically adds labels for non-main branch PRs
- Configurable title prefixes for branch-specific PRs
- Supports ignore rules for specific users or teams

### 🆕 New Features

#### 📏 PR Size Monitoring
Automatically warns when pull requests exceed recommended size limits:
- Configurable thresholds for additions/deletions
- Suggests breaking large PRs into smaller, reviewable chunks
- Helps maintain code review quality

#### 🔍 Code Quality Checks
Detects common code quality issues:
- **TODO/FIXME detection**: Flags incomplete code marked with TODO or FIXME comments
- **Code smell detection**: Identifies potential issues in changed files
- Configurable patterns for custom quality checks

#### 👥 Auto-Reviewer Assignment
Intelligent reviewer assignment based on:
- File path patterns (e.g., assign backend team for backend changes)
- Code ownership patterns
- Team-based routing
- Reduces manual reviewer assignment overhead

#### ✍️ Enhanced PR Description Validation
- Minimum description length requirements
- Section validation (e.g., requires "What", "Why", "How" sections)
- Template compliance checking
- Better guidance for contributors

## 📖 Configuration

### Quick Start

1. **Enable the bot** in your repository:
   - Go to [GitHub App Settings](https://github.com/organizations/ai-java/settings/installations/15390286)
   - Add your repository under "Repository access"

2. **Create configuration file**:
   Create `.github/ai-java-github-bot.yml` in your repository's default branch:

```yaml
---
# JIRA Configuration
jira:
  projectKey: "PROJECT" # Your JIRA project key
  insertLinksInPullRequests: true
  linkIssuesLimit: 3
  ignore:
    - user: dependabot[bot]
      titlePattern: ".*\\bmaven\\b.*\\bplugin\\b.*"
  ignoreFiles:
    - ".github"
    - "ci"
    - "build/config"

# PR Size Monitoring
prSize:
  enabled: true
  maxAdditions: 1000
  maxDeletions: 500
  maxFiles: 50
  warningThreshold: 0.8 # Warn at 80% of limits

# Code Quality Checks
codeQuality:
  enabled: true
  checkTodos: true
  checkFixmes: true
  todoPatterns:
    - "TODO"
    - "FIXME"
    - "XXX"
  ignorePatterns:
    - ".*test.*"

# Auto-Reviewer Assignment
autoReviewers:
  enabled: true
  rules:
    - paths:
        - "src/main/java/backend/**"
      reviewers:
        - "backend-team"
    - paths:
        - "src/main/java/frontend/**"
      reviewers:
        - "frontend-team"
      required: 1 # Require at least 1 reviewer from this team

# Develocity Build Scans
develocity:
  buildScan:
    addCheck: true
    tags:
      - column: "OS"
        pattern: "Linux"
      - column: "Java"
        pattern: "jdk-(.*)"
        replacement: "$1"

# License Agreement
licenseAgreement:
  enabled: true
  pullRequestTemplatePattern: .+(---.+---).+

# Pull Request Tasks
pullRequestTasks:
  enabled: true
  tasks:
    default:
      - Verify tests pass
      - Update documentation
      - Check code style
    bug:
      - Reproduce the issue
      - Add regression test
    improvement:
      - Update changelog

# Branch Labeling
branches:
  enabled: true
  titlePrefix: "[%s]"
  label: "branch-%s"
```

### Configuration Reference

#### PR Size Configuration
```yaml
prSize:
  enabled: true                    # Enable PR size checking
  maxAdditions: 1000              # Maximum lines added
  maxDeletions: 500                # Maximum lines deleted
  maxFiles: 50                     # Maximum files changed
  warningThreshold: 0.8           # Warning at 80% of limits
  ignore:                         # Ignore rules (same format as other sections)
    - user: dependabot[bot]
```

#### Code Quality Configuration
```yaml
codeQuality:
  enabled: true                    # Enable code quality checks
  checkTodos: true                 # Check for TODO comments
  checkFixmes: true                # Check for FIXME comments
  todoPatterns:                    # Custom patterns to detect
    - "TODO"
    - "FIXME"
    - "HACK"
  ignorePatterns:                  # Files/patterns to ignore
    - ".*test.*"
    - ".*Test.java"
```

#### Auto-Reviewer Configuration
```yaml
autoReviewers:
  enabled: true                    # Enable auto-reviewer assignment
  rules:
    - paths:                       # File path patterns (glob)
        - "src/main/java/api/**"
      reviewers:                   # List of reviewers or teams
        - "api-team"
        - "@backend-leads"
      required: 1                  # Minimum required reviewers
      notify: true                 # Notify reviewers via mention
```

## 🛠️ Development

### Prerequisites
- Java 21+
- Maven 3.9+
- GitHub App credentials

### Local Development

1. **Clone the repository**:
   ```bash
   git clone https://github.com/ai-java/ai-java-github-bot.git
   cd ai-java-github-bot
   ```

2. **Set up GitHub App**:
   - Register a test GitHub App on a playground repository
   - Follow the [quarkus-github-app guide](https://quarkiverse.github.io/quarkiverse-docs/quarkus-github-app/dev/register-github-app.html)

3. **Configure environment**:
   - Create `.env` file at the root with your GitHub App credentials
   - See [configuration guide](https://quarkiverse.github.io/quarkiverse-docs/quarkus-github-app/dev/create-github-app.html#_initialize_the_configuration)

4. **Run locally**:
   ```bash
   ./mvnw quarkus:dev
   ```

### Testing

Run tests with:
```bash
./mvnw test
```

Run specific test:
```bash
./mvnw test -Dtest=CheckPullRequestContributionRulesTest
```

## 🚢 Deployment

### Automatic Deployment

The bot is automatically deployed when changes are pushed to the `main` branch via GitHub Actions.

### Manual Deployment

1. Build the application:
   ```bash
   ./mvnw clean package
   ```

2. Deploy to OpenShift:
   ```bash
   ./mvnw clean package -Dquarkus.kubernetes.deploy=true
   ```

### Infrastructure

- **OpenShift Console**: [Production Console](https://console-openshift-console.apps.ospo-osci.z3b1.p1.openshiftapps.com/k8s/cluster/projects/prod-ai-java-infra)
- **GitHub App**: [App Settings](https://github.com/organizations/ai-java/settings/apps/ai-java-github-bot)
- **Configuration**: See `src/main/resources/application.properties`

## 📚 Architecture

### Technology Stack
- **Framework**: [Quarkus](https://quarkus.io/) - Supersonic Subatomic Java
- **GitHub Integration**: [quarkus-github-app](https://github.com/quarkiverse/quarkus-github-app)
- **Build Tool**: Maven
- **Runtime**: Java 21

### Key Components
- **Pull Request Checks**: `CheckPullRequestContributionRules`
- **JIRA Integration**: `EditPullRequestBodyAddIssueLinks`
- **Task Management**: `EditPullRequestBodyAddTaskList`
- **Build Scans**: `ExtractDevelocityBuildScans`
- **Branch Labeling**: `EditPullRequestAddBranchTagLabel`

## 🤝 Contributing

Contributions are welcome! Please ensure:
1. Your PR follows the contribution guidelines
2. All tests pass
3. Code is properly formatted
4. Documentation is updated

## 📝 License

See [LICENSE.txt](LICENSE.txt) for details.

## 🔗 Links

- [Quarkus Documentation](https://quarkus.io/)
- [quarkus-github-app Documentation](https://github.com/quarkiverse/quarkus-github-app)
- [GitHub App Development Guide](https://quarkiverse.github.io/quarkiverse-docs/quarkus-github-app/dev/)

---

**Made with ❤️ for the AI Java community**
