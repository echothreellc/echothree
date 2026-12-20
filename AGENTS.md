# Coding Conventions

- Always use modern Java switches with arrow-style `case ... ->` labels. Use switch expressions when producing a value; do not introduce traditional colon-style switch statements.
- Prefer a single return at the end of a method rather than scattered early returns throughout the method. Follow established patterns where they demonstrate otherwise.
- Use full, self-describing variable and parameter names. Preserve entity names, such as `periodKind` and `periodDescription`, rather than abbreviating them to `kind`, `description`, unless existing patterns abbreviate using a consistent name such as `entity`.
- Default to read-only lookups in Create commands. Use `ForUpdate` on an existing parent or other row referenced by a foreign key in the insert when the create must coordinate with another operation that locks that row, such as a cascading delete. Keep duplicate checks read-only. Under MySQL `READ COMMITTED`, a locking lookup that finds no match leaves the index slot available. Use the lookup to report existing duplicates and rely on the database unique constraint to enforce uniqueness during concurrent inserts.

# GitLab Workflow

- Complete the requested steps without redundant confirmation; required tool approvals still apply. Do not merge or close work items unless requested.
- Leave changes unstaged for review unless the user explicitly requests staging or a commit. Stage only intended files. Commit and push only when explicitly requested.
- Include the user's review edits for the issue when reviewing the diff, running checks, and preparing any requested commit.
- Prefix shell commands with `rtk`. Use `glab` or the GitLab API for the GitLab workflow. For `glab api` calls, specify `--hostname gitlab.echothree.com`. The project is `echothree/echothree`.
- Reuse known context and existing work items, branches, and merge requests. Match similar past items for titles, classification labels, and commit style (`#<issue>: <description>`).
- Use title case for GitLab work item titles. Preserve standard acronyms such as `XML`.
- The work item workflow is Open → To Do → Doing → Done.
- Record each workflow transition separately using `Workflow::To Do`, `Workflow::Doing`, and `Workflow::Done`. These scoped labels replace one another.
- When asked to mark a work item Done, apply `Workflow::Done` and keep the work item open. Close the GitLab work item only when the user explicitly requests closure of the work item itself.
- Create work items in Open, unassigned, and without an iteration.
- When a work item moves to To Do, assign it to the current iteration.
- When a work item moves to Doing, assign it to the authenticated GitLab user and create a related draft merge request. Accept the source branch name GitLab suggests for the draft merge request, even if it omits the issue number. Use the default target branch and let GitLab generate the closing issue reference.
- To create the draft from the CLI, check the project's `default_branch` and `issue_branch_template` and look for an existing related branch or merge request. For an ordinary issue with no custom template and no branch-name collision, GitLab's default branch suggestion is the issue IID followed by the lowercased, hyphenated title. Pass the branch name explicitly to `glab mr create`:

  ```sh
  rtk glab mr create --repo https://gitlab.echothree.com/echothree/echothree \
    --related-issue '<issue-iid>' --source-branch '<issue-branch>' \
    --target-branch '<default-branch>' --create-source-branch --draft \
    --title 'Resolve "<issue-title>"' --yes
  ```

  Omit `--create-source-branch` when reusing an existing source branch. `--related-issue` supplies the closing reference. Verify the draft and the generated `Closes #<issue-iid>` line, then fetch and switch to the issue branch with upstream tracking.
- When picking up an Open work item, move it to To Do first, then to Doing.
- Preserve unrelated changes. Pull with `--ff-only` before switching to the issue branch and run appropriate checks (`rtk ant compile` for Java/dependency changes and `rtk git diff --check`).
- Keep remote calls focused and outputs small. Batch independent reads, use mutation responses for verification, and avoid repeated lookups. After a timeout or interruption, check whether a write succeeded before retrying it.
- CLI details: set assignees with `-F 'assignee_ids=[<user-id>]'`; assign iterations with GraphQL `issueSetIteration`.

# Postman GraphQL Examples

- Add examples to the existing entity folder in the Echo Three collection. Use literal test names and values. For mappings identified by a pair, use the same literal pair in the Create and Delete examples.
- Format saved GraphQL request bodies with four-space indentation. Put each selected field on its own line, including fields in nested selection sets. Put each argument on its own indented line between the opening and closing parentheses, even when there is only one argument. Format object input fields one per line as well.
- Include separate **By Name** and **By ID** requests for Get, Edit, and Delete when the API supports both selectors. In rename examples, use distinct original and replacement names.
- Only the Create mutation saves the returned ID. In its post-response script, check HTTP 200 and `commandResult.hasErrors === false` before saving a lower camel case variable such as `serverId` with `pm.environment.set`. By ID requests read that variable from the active environment. Avoid collection variables and pre-request scripts that generate names.
- Omit `clientMutationId` from Postman mutation inputs and response selections. Keep Relay schema and test coverage for it.
- Run the saved examples against local WildFly with isolated test records and clean up the records they create.
