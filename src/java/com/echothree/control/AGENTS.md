### Command Conventions

- For Command classes that Get specific types of entities:
  - For Command classes getting multiple entities extend BasePaginatedMultipleEntitiesCommand
  - For Command classes getting a single entity extend BaseSingleEntityCommand
  - getUserVisit should only be called once and then reused
- For Command classes that Edit specific types of entities:
  - Extend BaseEditCommand
  - Use `editModeToEntityPermission(editMode)` with a permission-aware Logic or Control lookup instead of branching between read-only and for-update lookup methods.
  - For description edits, use the description as the edited entity and its owning entity as the lock entity.
- Prefer Logic-class `ByName` methods when available. Group independent `ByName` lookups together, with one `!hasExecutionErrors()` check before dependent work. After a direct Control lookup, test the returned entity for `null`.
- Create-result population is an exception to the execution-error guard: results may be populated whenever the returned entity is non-null, even if there are execution errors. Guard result population with an entity null check rather than `!hasExecutionErrors()`.
- Unknown-entity execution errors must include all names in the entity's complete unique key, ordered from parent names to the entity name. Unknown-description errors must additionally include `LanguageIsoName` last.
- Format all static `CommandSecurityDefinition` and `List<FieldDefinition>` assignments consistently:
  - Indent nested list entries one additional level.
  - Align closing parentheses with their assignment expression.
- Paginated multiple-entity Commands should support each indexed foreign-key retrieval path exposed by the Control
- A single-entity Command must accept the names required to resolve the complete unique key
- Do not request redundant names. For example, an `Item` supplies its `UnitOfMeasureKind`, so a single `PartyBucket` lookup requires only `UnitOfMeasureTypeName`.
- When a Command permits alternative identifiers, such as `PartyName`, `CompanyName`, or `WarehouseName`, expose all alternatives in GraphQL and leave them nullable so Command validation can enforce valid combinations

### Control Entity Sections

Use this order by default when organizing an entity type's section in a Control class. Include only groups the entity needs. When extending an existing section, follow its established layout. For example, `ColorControl` places choices after transfers, and `ServerControl` keeps some foreign-key counts next to their corresponding getters.

1. The entity type's section comment.
2. Injected factories and other dependencies specific to the section, in the established injection order.
3. Create methods.
4. Entity-instance methods.
5. Count methods, including counts filtered by foreign key.
6. Entity getters. Keep each lookup's overloads together, with the `EntityPermission` implementation first, then the `READ_ONLY` convenience method, then the `ForUpdate` convenience method for `READ_WRITE`. The convenience methods delegate to the permission-aware implementation.
7. The `get…Choices` method.
8. Transfer methods for an individual entity, a supplied collection, and then each required foreign-key variation.
9. Update methods, such as `update…FromValue`.
10. Delete methods for an individual entity, a supplied collection, and then each required relationship or foreign-key variation.

Place sections for related relationship entities after the owning entity's section and use the same ordering where applicable.

### Event Ownership

- For an entity that owns Active and Last Detail records, generally use the owning entity's PK as the primary target of `sendEvent`.
- For a dependent entity without that Detail pattern, generally send `MODIFY` on the primary entity it belongs to. Pass the dependent entity's PK as the related target and use `CREATE`, `MODIFY`, or `DELETE` as the related event type. When an edit creates a replacement row, use that row's PK for the related `MODIFY`. For example, `ColorControl` sends `MODIFY` on `Color` with `ColorDescription` as the related target.
- Follow established event ownership and event types when an entity has a specific convention.

### Forms, Results, Specs, and Edits Generation

- Forms, Results, Specs, and Edits are defined as interfaces in `...common.form`, `...common.result`, `...common.spec`, and `...common.edit` packages
- Concrete implementations and factories are automatically generated during the build process (`ant compile`)
- Generated code is located in the `generated/` directory
- Use the generated factories via Beans or Services to instantiate these objects (e.g., `ContactBean.getGetContactMechanismsForm()`, `ContactService.getGetContactMechanismsResult()`)
- Always run `ant compile` after adding or modifying these interfaces to ensure the factories are up to date

### GraphQL Conventions

- In GraphQL `*Object` classes, load versioned entity details on demand through a private getter. Cache the detail in a nullable field marked `// Optional, use get<Entity>Detail()`, and have resolvers call that getter. Preserve the entity's existing choice of `getActiveDetail()` or `getLastDetail()`. Keep detail lookups out of constructors and field initializers so queries that select only fields such as `id` skip the lookup. Follow `EntityTypeObject` for the pattern.
- GraphQL query parameters must match the corresponding Command's complete parameter set except `EntityRef`, which must never be exposed as a GraphQL query argument or mutation input field. Map `Uuid` to `id` with `@GraphQLID`.
- Apply `@GraphQLNonNull` when the Command field definition marks the parameter as required.
- Exception for alternative identifiers: when a Command requires an identifier but permits alternatives, and GraphQL exposes only one of those alternatives, mark the remaining GraphQL identifier `@GraphQLNonNull` even if its individual Command field is optional. For example, `sourceId` and `targetId` are required for `link`, `createLink`, and `deleteLink` because GraphQL omits their EntityRef alternatives. Identifiers used as optional list filters remain nullable.
