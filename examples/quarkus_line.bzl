"""Repository exposing line-dependent labels to the examples.

Some APIs moved to new Maven coordinates between Quarkus lines, so their
`@maven` target names differ. Jakarta CDI is `jakarta.enterprise:jakarta.enterprise.cdi-api`
up to 4.1 and `jakarta.cdi:jakarta.cdi-api` from 5.0 (Quarkus 4). BUILD files
can't read QUARKUS_LINE from MODULE.bazel, so this repository gives them stable
aliases instead:

    deps = ["@quarkus_line//:cdi_api"]
"""

def _quarkus_line_impl(rctx):
    rctx.file("BUILD.bazel", "".join([
        """\
alias(
    name = "{name}",
    actual = "{actual}",
    visibility = ["//visibility:public"],
)
""".format(name = name, actual = actual)
        for name, actual in sorted(rctx.attr.aliases.items())
    ]))
    rctx.file("defs.bzl", 'QUARKUS_LINE = "{}"\n'.format(rctx.attr.line))

quarkus_line = repository_rule(
    implementation = _quarkus_line_impl,
    attrs = {
        "aliases": attr.string_dict(mandatory = True, doc = "Alias name -> label of the actual target"),
        "line": attr.string(mandatory = True, doc = "Selected Quarkus line"),
    },
)
