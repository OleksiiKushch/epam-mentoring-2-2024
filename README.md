# EPAM AEM Mentoring Program: Intermediate [Q2_2024]

## Modules

* core: Java bundle ("API" bundle) containing the contracts (Java interfaces) for core functionality.
* core.impl: Java bundle containing all implementations of the core bundle functionality and more. This includes OSGi services, listeners or schedulers, as well as component-related Java code such as servlets or request filters.
* ui.apps: contains the /apps (and /etc) parts of the project, ie JS&CSS clientlibs, components, and templates.
* ui.content: contains sample content using the components from the `ui.apps`.
* ui.config: contains runmode specific OSGi configs for the project.
* all: a single content package that embeds all of the compiled modules (bundles and content packages) including any vendor dependencies.

## Prerequisites

* **Java 11** required to build and run the project
* Maven 3

## How to build

To build all the modules run in the project root directory the following command with Maven 3:

    mvn clean install

To build all the modules and deploy the `all` package to a local instance of AEM, run in the project root directory the following command:

    mvn clean install -PautoInstallSinglePackage

Or to deploy it to a publish instance, run

    mvn clean install -PautoInstallSinglePackagePublish

Or alternatively

    mvn clean install -PautoInstallSinglePackage -Daem.port=4503

Or to deploy only the bundle to the author, run

    mvn clean install -PautoInstallBundle

Or to deploy only a single content package, run in the sub-module directory (i.e `ui.apps`)

    mvn clean install -PautoInstallPackage

IMPORTANT: After build don't forget to install package: `/content-packages/task-11-msm-1.zip`. Because after restarting AEM (stopping and starting it again), you will get a 503 error and won’t be able to open http://localhost:4502/aem/start.html or for example http://localhost:4502/crx/de/index.jsp. This happens because the required paths are missing, and they are normally created by the package. During AEM startup, the RepoInit script that sets ACLs for these paths will fail.
TODO: Implement automatic package installation after build.

## Testing

### Unit tests

This show-cases classic unit testing of the code contained in the bundle. To
test, execute:

    mvn clean test

## ClientLibs

The frontend module is made available using an [AEM ClientLib](https://helpx.adobe.com/experience-manager/6-5/sites/developing/using/clientlibs.html). When executing the NPM build script, the app is built and the [`aem-clientlib-generator`](https://github.com/wcm-io-frontend/aem-clientlib-generator) package takes the resulting build output and transforms it into such a ClientLib.

A ClientLib will consist of the following files and directories:

- `css/`: CSS files which can be requested in the HTML;
- `less/`: LESS (CSS preprocessor) files which can be requested in the HTML (like css/);
- `css.txt` (tells AEM the order and names of files in `css/` so they can be merged);
- `js/`: JavaScript files which can be requested in the HTML;
- `js.txt` (tells AEM the order and names of files in `js/` so they can be merged;
- `resources/`: Source maps, non-entrypoint code chunks (resulting from code splitting), static assets (e.g. icons), etc;
