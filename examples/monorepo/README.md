# Monorepo example

Two Quarkus apps and one shared library, laid out the way a monorepo grows:

```
examples/monorepo/
├── libs/greeting/   quarkus_library: GreetingService, an @ApplicationScoped CDI bean
└── apps/
    ├── hello/       REST                       → :8082/hello/{name}
    └── admin/       REST + SmallRye Health     → :8083/admin, :8083/q/health/ready
```

```bash
bazel run //examples/monorepo/apps/hello      # curl localhost:8082/hello/Bazel
bazel run //examples/monorepo/apps/admin      # curl localhost:8083/q/health/ready
examples/monorepo/check_incremental.sh        # what a one-line change rebuilds
```

## What it shows

- **Shared CDI beans.** Both apps `@Inject GreetingService` from `libs/greeting`. The library has no
  `beans.xml`: the augmentor indexes internal Bazel JARs, so ArC finds its beans.
- **Extensions per app.** Only `admin` lists SmallRye Health, so only `admin` serves `/q/health`.
  Every app resolves from the same `@maven`, but each one gets only the extensions its target lists.
- **Boundaries.** `libs/greeting` is visible only to `//examples/monorepo/apps/...`. Another package
  that depends on it fails at analysis time.
- **Incremental builds.** `check_incremental.sh` edits a file, rebuilds, and reads Bazel's `--explain`
  log. CI runs it on every push:

  | Change | Augmentations | App recompilations |
  |---|---|---|
  | A line in `apps/hello` | `hello` only | `hello` only |
  | A method body in `libs/greeting` | `hello` and `admin` | none: apps compile against the library's header JAR, which didn't change |

  Augmentation reads the full runtime classpath, so any change in a library re-augments every app that
  uses it. Keeping shared libraries small and stable keeps that set small.
