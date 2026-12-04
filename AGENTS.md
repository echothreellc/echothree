# Coding Conventions

- Always use modern Java switches with arrow-style `case ... ->` labels. Use switch expressions when producing a value; do not introduce traditional colon-style switch statements.
- Prefer a single return at the end of a method rather than scattered early returns throughout the method. Follow established patterns where they demonstrate otherwise.
- Use full, self-describing variable and parameter names. Preserve entity names, such as `periodKind` and `periodDescription`, rather than abbreviating them to `kind`, `description`, unless existing patterns abbreviate using a consistent name such as `entity`.

# GitLab Workflow

- Complete the requested steps without redundant confirmation; required tool approvals still apply. Do not merge or close work items unless requested.
- Leave changes unstaged for review unless the user explicitly requests staging or a commit. Stage only intended files. Commit and push only when explicitly requested.
- Include the user's review edits for the issue when reviewing the diff, running checks, and preparing any requested commit.
- Prefix shell commands with `rtk` and prefer `glab` over browser automation. For API calls, specify `--hostname gitlab.echothree.com`; this project is `echothree/echothree`.
- Reuse known context and existing work items, branches, and merge requests. Match similar past items for titles, classification labels, and commit style (`#<issue>: <description>`).
- Use title case for GitLab work item titles. Preserve standard acronyms such as `XML`.
- The work item workflow is Open → To Do → Doing → Done.
- Record each workflow transition separately using `Workflow::To Do`, `Workflow::Doing`, and `Workflow::Done`. These scoped labels replace one another.
- Create work items in Open, unassigned, and without an iteration.
- When a work item moves to To Do, assign it to the current iteration.
- When a work item moves to Doing, assign it to the authenticated GitLab user and create a related draft merge request. Accept the source branch name GitLab suggests for the draft merge request, even if it omits the issue number. Use the default target branch and let GitLab generate the closing issue reference.
- When picking up an Open work item, move it to To Do first, then to Doing.
- Preserve unrelated changes. Pull with `--ff-only` before switching to the issue branch and run appropriate checks (`rtk ant compile` for Java/dependency changes and `rtk git diff --check`).
- Keep remote calls focused and outputs small. Batch independent reads, use mutation responses for verification, and avoid repeated lookups. After a timeout or interruption, check whether a write succeeded before retrying it.
- CLI details: set assignees with `-F 'assignee_ids=[<user-id>]'`; assign iterations with GraphQL `issueSetIteration`.
