# GitHub Actions Workflows

GitHub Actions [Reusable Workflows](https://docs.github.com/en/actions/sharing-automations/reusing-workflows) used in
SoftwareMill projects.\
If you use a workflow from this repository, please add its usage to the corresponding section
`List of repositories using this workflow` in this document.

## Architecture

1. All Workflows [have to be located](https://docs.github.com/en/actions/sharing-automations/reusing-workflows#creating-a-reusable-workflow)
   in the `.github/worksflows` path, otherwise GitHub Actions won't be able to use them.
2. Actions and Workflows differ in GitHub Actions. This repository contains Workflows, and one Action used by them
   (the [dependencies cache](#dependencies-cache)).

   - [Action](https://docs.github.com/en/actions/about-github-actions/understanding-github-actions#actions) is a
     self-contained piece of code written e.g. in JS.

     ```yaml
     example-action-use:
       uses: actions/checkout@v4
     ```
     
   - [Workflow](https://docs.github.com/en/actions/about-github-actions/understanding-github-actions#workflows) is not a
     code, but a collection of correlated Actions contained in yaml files.

     ```yaml
     example-workflow-use:
       uses: softwaremill/github-actions-workflows/.github/workflows/auto-merge.yml@main
     ```

#### Helpful links

- [Reusable Workflows Docs](https://docs.github.com/en/actions/sharing-automations/reusing-workflows)
- [Workflow syntax](https://docs.github.com/en/actions/writing-workflows/workflow-syntax-for-github-actions)
- [GitHub Actions Formatting conventions](https://nimblehq.co/compass/development/code-conventions/github-actions/)

## List of reusable workflows

1. [Auto Merge](#auto-merge)
2. [Label](#label)
3. [Scala Steward](#scala-steward)
4. [Publish Release](#publish-release)
5. [Mima](#mima)
6. [Build Scala](#build-scala)
7. [Test Report](#test-report)
8. [Dependencies cache](#dependencies-cache): Prefetch Dependencies, Save Dependencies Cache, and variants of Build
   Scala, Mima and Publish Release

## List of org-wide workflows

These run and live in this repository (they are not called via `uses:`); they act across the organisation.

1. [Dependabot Cooldown](#dependabot-cooldown)

## [Auto Merge](./.github/workflows/auto-merge.yml)

This workflow is responsible for merging pull requests that are ready to be merged.

### Usage

```yaml
  auto-merge:
    # only for PRs by softwaremill-ci
    if: github.event.pull_request.user.login == 'softwaremill-ci'
    needs: [ ci, mima, label ]
    uses: softwaremill/github-actions-workflows/.github/workflows/auto-merge.yml@main
    secrets: inherit
```

## [Label](./.github/workflows/label.yml)

This workflow is responsible for labeling pull requests. It attaches label if there is exactly one file changed by
steward and this file belongs to a whitelist specified by `labeler.yml`

### Usage

```yaml
  label:
    # only for PRs by softwaremill-ci
    if: github.event.pull_request.user.login == 'softwaremill-ci'
    uses: softwaremill/github-actions-workflows/.github/workflows/label.yml@main
    secrets: inherit
```

## [Scala Steward](./.github/workflows/scala-steward.yml)

This workflow is responsible for running Scala Steward.

It applies a central default config ([`default.scala-steward.conf`](./default.scala-steward.conf)) that enforces a supply-chain cooldown (`updates.cooldown.minimumAge = "3 days"`), so new dependency versions are not adopted until they have matured. A repository's own `.scala-steward.conf` (pins, ignores, per-dependency overrides) is still applied on top and takes precedence per field.

### Usage

```yaml
name: Scala Steward

# This workflow will launch at 00:00 every day
on:
  schedule:
    - cron: '0 0 * * *'
  workflow_dispatch:

permissions:
  contents: write        # Required to checkout and push changes
  pull-requests: write   # Required to create PRs for dependency updates

jobs:
  scala-steward:
    uses: softwaremill/github-actions-workflows/.github/workflows/scala-steward.yml@main
    secrets:
      github-token: ${{ secrets.SOFTWAREMILL_CI_PR_TOKEN }}
    with:
      java-version: '21'
```

#### List of input params

| Name         | Description                       | Required | Default | Example     |
|--------------|-----------------------------------|----------|---------|-------------|
| java-version | Java version used in the workflow | No       | '17'    | '21'        |
| java-opts    | Java options used in the workflow | No       | ""      | "-Xmx3000M" |

## [Publish Release](./.github/workflows/publish-release.yml)

This workflow is responsible for publishing build artifacts and release notes of scala projects.
It uses multiple secrets so clause `secrets: inherit` has to be added to the workflow definition.

### Usage

```yaml
  publish-release:
    uses: softwaremill/github-actions-workflows/.github/workflows/publish-release.yml@main
    secrets: inherit
    with:
      java-version: '21'
      java-opts: "-Xmx3000M -Dsbt.task.timings=true"
      sttp-native: 1
```

#### List of input params

| Name               | Description                                                                     | Required | Default  | Example                             |
|--------------------|---------------------------------------------------------------------------------|----------|----------|-------------------------------------|
| java-version       | Java version used in the workflow                                               | No       | '17'     | '21'                                |
| java-opts          | Java options used in the workflow                                               | No       | ""       | "-Xmx3000M -Dsbt.task.timings=true" |
| sbt-runner-version | Version of the sbt runner                                                       | No       | "2.0.10" | "1.12.0"                            |
| sttp-native        | Flag indicating if the sttp-native should be included in the aggregate projects | No       | 0        | 1                                   |

## [Mima](./.github/workflows/mima.yml)

This workflow is responsible for running MiMa (binary compatibility checker).

### Usage

```yaml
  mima:
    uses: softwaremill/github-actions-workflows/.github/workflows/mima.yml@main
    with:
      java-version: '21'
      java-opts: "-Xmx4G"
```

#### List of input params

| Name               | Description                       | Required | Default  | Example                             |
|--------------------|-----------------------------------|----------|----------|-------------------------------------|
| java-version       | Java version used in the workflow | No       | '17'     | '21'                                |
| java-opts          | Java options used in the workflow | No       | ""       | "-Xmx3000M -Dsbt.task.timings=true" |
| sbt-runner-version | Version of the sbt runner         | No       | "2.0.10" | "1.12.0"                            |
| timeout-minutes    | Timeout of the job, in minutes    | No       | 30       | 60                                  |

## [Build Scala](./.github/workflows/build-scala.yml)

This workflow is responsible for building Scala projects.

### Usage

```yaml
  build-scala:
    uses: softwaremill/github-actions-workflows/.github/workflows/build-scala.yml@main
    with:
      java-version: '21'
      java-opts: '-Xmx3000M -Dsbt.task.timings=true'
      sttp-native: 1
      install-libidn11: true
```

#### List of input params

| Name                  | Description                                                                     | Required | Default  | Example                             |
|-----------------------|---------------------------------------------------------------------------------|----------|----------|-------------------------------------|
| java-version          | Java version used in the workflow                                               | No       | '17'     | '21'                                |
| java-opts             | Java options used in the workflow                                               | No       | ""       | "-Xmx3000M -Dsbt.task.timings=true" |
| sbt-runner-version    | Version of the sbt runner                                                       | No       | "2.0.10" | "1.12.0"                            |
| sttp-native           | Flag indicating if the sttp-native should be included in the aggregate projects | No       | 0        | 1                                   |
| install-libidn11      | Flag indicating if the libidn11 library should be installed                     | No       | false    | true                                |
| install-libidn2       | Flag indicating if the libidn2 library should be installed                      | No       | false    | true                                |
| compile-documentation | Flag indicating if the project documentation should be compiled                 | No       | false    | true                                |
| timeout-minutes       | Timeout of the job, in minutes                                                  | No       | 60       | 120                                 |

## [Test Report](./.github/workflows/test-report.yml)

This workflow is responsible for generating test reports.

### Usage

```yaml
  test-report:
    uses: softwaremill/github-actions-workflows/.github/workflows/test-report.yml@main
```

## Dependencies cache

A dependencies (sbt, coursier) cache shared by all jobs of a CI workflow. Compared to `setup-java`'s `cache: 'sbt'`,
used by the workflows above:

- a dependency update doesn't invalidate the cache: only the new dependencies are downloaded, by one job (instead of
  every job in parallel, which Maven Central rate-limits with HTTP 429s);
- the cache is saved only on the default branch, so other branches' entries don't evict it (each repository has 10GB).

Requests to Maven Central are sent with a user agent naming the repository, so that Maven Central can identify them
(instead of the user agent shared by all coursier users). It's set by the
[maven-central-user-agent](./.github/actions/maven-central-user-agent/action.yml) action (which jobs without the cache
can use as well) in `_JAVA_OPTIONS`, which replaces the project's own value, and makes each JVM print
`Picked up _JAVA_OPTIONS: ...` to stderr.

### How it works

The cache is a GitHub Actions cache entry, saved only on the default branch. Each CI run:

1. `prefetch-deps` restores the latest cache, runs `sbt update`, and uploads the files it downloaded as the
   `deps-delta-prefetch` artifact (on all branches). For sbt 2 builds, `update` also downloads the Scala 2.12 compiler
   bridge sources, using the [prefetch-compiler-bridges](./.github/actions/prefetch-compiler-bridges/action.yml)
   action: otherwise, all 2.12 jobs download them at once, when compiling;
2. the other jobs restore the latest cache plus that artifact; on the default branch, they also upload the files they
   downloaded on their own (e.g. MiMa's previous versions) as `deps-delta-<name>` artifacts;
3. on the default branch, `save-deps-cache` adds all `deps-delta-*` artifacts to the latest cache, and saves it as a
   new entry. It does nothing if no job downloaded anything.

Only `save-deps-cache` saves: an entry saved by a single job would hold only that job's downloads, and entries can't be
merged.

Files are never removed from the cache, so it grows with every dependency update. To start it from scratch (e.g.
when restoring takes long), delete the repository's caches: `gh cache delete --all --repo <owner>/<repo>`.

The `-deps-cache` workflows are copies of the workflows above: change both when changing one.

### Usage

Use the `-deps-cache` variants of the workflows (with the same inputs as [Build Scala](#build-scala),
[Mima](#mima) and [Publish Release](#publish-release)), and add the `prefetch-deps` and `save-deps-cache` jobs:

```yaml
  prefetch-deps:
    uses: softwaremill/github-actions-workflows/.github/workflows/prefetch-deps.yml@main
    with:
      java-opts: '-Xmx4G'
      sttp-native: 1

  build:
    needs: [prefetch-deps]
    uses: softwaremill/github-actions-workflows/.github/workflows/build-scala-deps-cache.yml@main
    with:
      java-opts: '-Xmx4G'
      sttp-native: 1

  mima:
    needs: [prefetch-deps]
    uses: softwaremill/github-actions-workflows/.github/workflows/mima-deps-cache.yml@main
    with:
      java-opts: '-Xmx4G'

  save-deps-cache:
    # all jobs that use the cache, so that their downloads are saved
    needs: [build, mima]
    # also when a job failed
    if: ${{ !cancelled() }}
    uses: softwaremill/github-actions-workflows/.github/workflows/save-deps-cache.yml@main

  # only reads the cache, so it's not in save-deps-cache's needs
  publish:
    uses: softwaremill/github-actions-workflows/.github/workflows/publish-release-deps-cache.yml@main
    # ...
```

`prefetch-deps` must run whenever any job which needs it runs (so its `if` is the OR of their conditions, or none):
otherwise, these jobs are skipped. For the same reason, a failure in its setup skips them (a failed download doesn't).
Give it the same `sttp-native` as these jobs; if they cross-build (`+compile`, `+test`), set
`update-command: '+update'`. A job that doesn't depend on `prefetch-deps` still works, but may download dependencies
itself.

Only CI runs on the default branch update the cache. Merges made with the default `GITHUB_TOKEN` don't start
workflows, so without a token for [Auto Merge](#auto-merge) (`github-token: ${{ secrets.SOFTWAREMILL_CI_PR_TOKEN }}`),
Scala Steward's merges never update the cache.

#### List of input params of Prefetch Dependencies

| Name               | Description                                                                     | Required | Default  | Example      |
|--------------------|---------------------------------------------------------------------------------|----------|----------|--------------|
| java-version       | Java version used in the workflow                                               | No       | '17'     | '21'         |
| java-opts          | Java options used in the workflow                                               | No       | ""       | "-Xmx4G"     |
| sbt-runner-version | Version of the sbt runner                                                       | No       | "2.0.10" | "1.12.0"     |
| sttp-native        | Flag indicating if the sttp-native should be included in the aggregate projects | No       | 0        | 1            |
| update-command     | sbt command which downloads the dependencies of all projects                    | No       | "update" | "+update"    |
| env                | Environment variables for sbt, as KEY=VALUE lines                               | No       | ""       | "WITH_ZIO=1" |

### Usage in your own jobs

Jobs which aren't defined by the workflows above can use the cache directly, through the
[deps-cache action](./.github/actions/deps-cache/action.yml). Such a job should depend on `prefetch-deps`, and be
listed in the `needs` of `save-deps-cache`:

```yaml
  ci:
    needs: [prefetch-deps]
    # ...
    steps:
      # ... checkout, setup-java (without `cache: 'sbt'`), setup-sbt
      - name: Restore dependencies cache
        uses: softwaremill/github-actions-workflows/.github/actions/deps-cache@main
      # ... build steps
      - name: Upload dependencies cache delta
        if: ${{ !cancelled() }}
        uses: softwaremill/github-actions-workflows/.github/actions/deps-cache@main
        with:
          mode: upload-delta
          # unique within the run
          name: ci-${{ matrix.scala-version }}-${{ matrix.java }}
```

A project can also define its own `prefetch-deps` job, based on [prefetch-deps.yml](./.github/workflows/prefetch-deps.yml).
It must keep `disk-cache: false` in `setup-sbt` (otherwise, `update` can be answered from sbt 2's disk cache, without
downloading the dependencies), and the `prefetch-compiler-bridges` step.

## [Install scala-cli](./.github/actions/install-scala-cli/action.yml)

An action which installs the scala-cli launcher from GitHub releases. Use it instead of `VirtusLab/scala-cli-setup`,
which resolves scala-cli from Maven Central, and fails when it's rate-limited.

```yaml
      - uses: softwaremill/github-actions-workflows/.github/actions/install-scala-cli@main
        with:
          version: '1.20.0' # optional
```

scala-cli still downloads the Scala compiler and the scripts' dependencies from Maven Central; use the
[dependencies cache](#dependencies-cache) to cache them.

## [Dependabot Cooldown](./.github/workflows/dependabot-cooldown.yml)

A central, self-maintaining job that lives and runs in this repository and patches Dependabot configs across the org.
New dependency versions are held for `cooldown-days` days before Dependabot proposes a *version* update, so a
compromised release has time to be detected before adoption. Security updates (published GHSA/CVE advisories) bypass
the cooldown and are unaffected.

Dependabot has no org-wide / remote config, so a `cooldown` block must live statically in each repo's file. Instead of
maintaining a hand-written repo list (which drifts) or asking every repo to opt in with its own caller workflow, this
workflow **discovers** the target set at run time and **fans out** over it:

1. **discover** — enumerates the repos the GitHub App is installed on, keeps the active (non-archived, non-fork) ones
   that actually contain a Dependabot config, minus the `EXCLUDE` policy list, and emits a matrix.
2. **patch** — one matrix job per discovered repo: mints a short-lived token scoped to just that repo, patches
   `cooldown.default-days` on every `updates:` entry (surgically, preserving comments and key order), and opens a PR.

The `cooldown-days` value is a single central knob: it defaults to `3`, and can be set ad-hoc via `workflow_dispatch`.
The patch is strict — it overwrites any existing `default-days`, so the central policy stays the source of truth. PRs
are opened with the App token, so the target repo's own CI runs on the cooldown PR (unlike `GITHUB_TOKEN`, which cannot
trigger downstream workflows). PRs are left for review and are not auto-merged.

### Prerequisites (one-time, org admin)

Register a GitHub App in the `softwaremill` org and install it on the repositories that should carry the cooldown:

- **Permissions:** `contents: write`, `pull-requests: write`, `metadata: read`.
- **Installation:** the app's installed repositories are the candidate universe for discovery — install it org-wide (the
  file-presence filter scopes it) or only on the repos you want covered.
- Store the app's **client ID** in the secret `DEPENDABOT_COOLDOWN_APP_CLIENT_ID` and its **private key**
  in the secret `DEPENDABOT_COOLDOWN_APP_KEY`.

The App private key is the only standing secret; every runtime token is repo-scoped and expires in ~1 hour.

### Usage

Nothing to add to individual repositories. The workflow runs on a weekly schedule and can be triggered manually:

- **Retune the whole fleet:** `workflow_dispatch` with `cooldown-days: '7'`.
- **Targeted re-run:** `workflow_dispatch` with `repos: 'tapir bootzooka'` to patch a specific subset instead of running
  discovery.
- **Exclude a repo from policy:** add its name to the `EXCLUDE` env list in the workflow.

If a discovered repository has no `.github/dependabot.yml` (or `.yaml`), that matrix job is a no-op.

#### List of dispatch inputs

| Name          | Description                                                          | Required | Default | Example          |
|---------------|----------------------------------------------------------------------|----------|---------|------------------|
| cooldown-days | Number of days a new version is held before a bump PR                | No       | '3'     | '7'              |
| repos         | Explicit repo list to patch instead of discovery (comma/space-sep.)  | No       | ''      | 'tapir bootzooka'|

## Remarks

- All workflows using sbt with ubuntu 24.04 need to add `setup-sbt` step because sbt was removed from the image as
  described [here](https://github.com/sbt/setup-sbt?tab=readme-ov-file#december-2024).

## List of actions used in workflows

| action                                                                                              | version | description                                                            |
|-----------------------------------------------------------------------------------------------------|---------|------------------------------------------------------------------------|
| [actions/cache](https://github.com/actions/cache)                                                   | v6      | restores and saves the dependencies cache                              |
| [actions/checkout](https://github.com/actions/checkout)                                             | v7      | checks-out your repository under $GITHUB_WORKSPACE                     |
| [actions/create-github-app-token](https://github.com/actions/create-github-app-token)               | v3      | creates GitHub App tokens for the Dependabot cooldown workflow         |
| [actions/download-artifact](https://github.com/actions/download-artifact)                           | v8      | downloads artifacts uploaded by other jobs of the workflow run         |
| [actions/setup-java](https://github.com/actions/setup-java)                                         | v6      | downloads Java, configures runners, caches dependencies                |
| [actions/upload-artifact](https://github.com/actions/upload-artifact)                               | v7      | uploads artifacts from the workflow's workspace to be downloaded later |
| [dorny/test-reporter](https://github.com/dorny/test-reporter)                                       | v3      | generates test reports and uploads them as workflow artifacts.         |
| [pascalgn/automerge-action](https://github.com/pascalgn/automerge-action)                           | v0.16.4 | automatically merges PRs with `automerge` label                        |
| [release-drafter/release-drafter](https://github.com/release-drafter/release-drafter)               | v8      | drafts release notes based on merged pull requests                     |
| [sbt/setup-sbt](https://github.com/sbt/setup-sbt)                                                   | v1      | enables `sbt` runner                                                   |
| [scala-steward-org/scala-steward-action](https://github.com/scala-steward-org/scala-steward-action) | v2      | automates dependency updates for Scala projects                        |
| [srvaroa/labeler](https://github.com/srvaroa/labeler)                                               | v1      | manages labels for both Pull Requests and Issues                       | 
