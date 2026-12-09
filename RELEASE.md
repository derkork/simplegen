# How to release

Releases are built, signed and uploaded by GitHub Actions (`.github/workflows/release.yaml`) when a tag named `simplegen-<version>` is pushed.

## Secrets

The release workflow needs these repository secrets:

- `OSSRH_USERNAME` / `OSSRH_TOKEN`: a user token from the [Central Portal](https://central.sonatype.com/) (Account > Generate User Token). The names are historic, the old OSSRH service is shut down.
- `MAVEN_GPG_PRIVATE_KEY` / `MAVEN_GPG_PASSPHRASE`: the GPG key used to sign the artifacts. Its public key must be available on a public key server.

Before a release, run the "Check release credentials" workflow (Actions tab, or `gh workflow run check-release-credentials.yaml`). It checks the GPG key and the token without publishing anything.

## Building the release

1. Set the new version and update the example project:

   ```bash
   mvn versions:set -DnewVersion=<new version> -DgenerateBackupPoms=false
   ```

   Then set `simplegen-version` in `simplegen-maven-example/pom.xml` to the new version.
2. Add the release to `CHANGES.md`. List breaking changes in a separate `### Breaking changes` section at the top of the release.
3. Merge these changes into `master`.
4. Tag the merge commit and push the tag:

   ```bash
   git tag simplegen-<new version>
   git push origin simplegen-<new version>
   ```

5. The release workflow uploads the artifacts to the Central Portal and creates a GitHub release with `simplegen-bundle.jar`.
6. The upload is not published automatically. Check the deployment at https://central.sonatype.com/publishing/deployments and publish it there.
