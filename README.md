# guice-diagnostics

## Introduction

This plugin provides a diagnostic endpoint for Jenkins that shows the Guice dependency injection bindings.
An administrator can call `{jenkinsRoot}/guice-diagnostics` and get a JSON representation of all the Guice modules and their bindings understood by Jenkins.
It's especially useful for automated tests, ensuring that Jenkins wires up dependencies as expected at runtime.

## Contributing

Refer to our [contribution guidelines](https://github.com/jenkinsci/.github/blob/master/CONTRIBUTING.md)

## LICENSE

Licensed under Apache 2.0, see [LICENSE](LICENSE)
