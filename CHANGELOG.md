# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres
to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.3.0] - 2026-12-30

### Added

- The release JSON files now contain the download count of every Modrinth version (`downloads`) and CurseForge
  file (`totalDownloads`) of a release, not only the totals per platform.

## [1.2.0] - 2026-12-30

### Added

- A page for every release of a component, at `releases/<release name>.html`, and a page listing all releases, at
  `releases/index.html`. They are rendered from the `release.html` and `releases.html` templates in the root of the
  site, when those exist, and are added to the sitemap. Components without docs get these pages as well.
- A navigation item with `"releases": true` in `nav.json` links to the releases page of the component, also from
  versions of its docs that aren't the latest. It is hidden when the component has no releases.

## [1.1.0] - 2026-12-30

### Added

- A `recipes::<item id>[]` block macro that shows the recipes producing an item, read from the `recipes.json`
  and `items.json` files of a component's docs.
- A `var:<path>[]` inline macro that shows a value from the `variables.json` file of a component's docs.
  Values can be nested in objects and are referred to with a dotted path. True and false are shown as Yes and No.

## [1.0.0] - 2026-12-29

### Changed

- Building a site is a lot faster and uses less memory.
- Pages are parsed with a single Asciidoctor instance per thread instead of a new instance for every page.
- Components are rendered concurrently.
- Versions are downloaded as a GitHub zipball containing only the docs and the changelog, instead of being cloned.
- Versions and releases are retrieved concurrently.
- GitHub releases are retrieved with fewer requests.
- Updated dependencies, including AsciidoctorJ 3.

### Fixed

- Sorting versions no longer fails when a snapshot version is compared with another version.

## [0.6.6] - 2026-12-29

## [0.6.5] - 2026-12-29

### Fixed

- A GitHub release without a description no longer breaks the build.

## [0.6.4] - 2026-02-11

## [0.6.3] - 2025-03-29

## [0.6.2] - 2025-03-29

### Fixed

- Snapshot components now get the latest version as current version in the releases overview.
- Milestone and beta releases are now sorted correctly.

## [0.6.1] - 2025-03-29

### Fixed

- Ability to set the snapshot component version as the latest one.

## [0.6.0] - 2025-03-29

### Added

- Renderer for releases provides more information about release platforms now.

## [0.5.2] - 2025-03-27

### Fixed

- Fixed inline images in a list item not loading.

## [0.5.1] - 2025-03-26

### Fixed

- Fixed inline images not loading.

## [0.5.0] - 2025-03-26

### Added

- Support for inline images and images in a table.
- Multiple GitHub repositories are supported for a single component now.

### Changed

- The GitHub snapshot branch is optional now for a component.

### Fixed

- Page title escaping for special characters.
- Blockquote styling.
- Failing to build when using `xref` on a page that contains an image.

## [0.4.1] - 2024-08-16

### Fixed

- Articles are retrieved from snapshot version if possible.
- Playbook filename is now a command line argument. Default is `playbook.json`.

## [0.4.0] - 2024-08-15

### Added

- Support for article pages.
- Support for RSS feed generation for articles.

### Changed

- Snapshot versions are no longer considered the latest version.

### Fixed

- Asciidoc Xref bug on Windows.

## [0.3.0] - 2023-12-25

### Added

- Support for images.

## [0.2.3] - 2023-12-24

### Fixed

- Fixed insufficient logging.

## [0.2.2] - 2023-12-24

### Fixed

- Fixed release version ordering.

## [0.2.1] - 2023-12-24

### Fixed

- Fixed trying to generate sitemap for empty component.

## [0.2.0] - 2023-12-24

### Added

- Added sitemap generation.

## [0.1.2] - 2023-12-23

### Fixed

- Fixed Thymeleaf layout plugin not working with shadow JAR.

## [0.1.1] - 2023-12-23

### Fixed

- Fixed JAR not being executable.

## [0.1.0] - 2023-12-23

### Added

- Initial release.

[unreleased]: https://github.com/refinedmods/refinedsites/compare/v1.3.0...HEAD
[1.3.0]: https://github.com/refinedmods/refinedsites/compare/v1.2.0...v1.3.0
[1.2.0]: https://github.com/refinedmods/refinedsites/compare/v1.1.0...v1.2.0
[1.1.0]: https://github.com/refinedmods/refinedsites/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/refinedmods/refinedsites/compare/v0.6.6...v1.0.0
[0.6.6]: https://github.com/refinedmods/refinedsites/compare/v0.6.5...v0.6.6
[0.6.5]: https://github.com/refinedmods/refinedsites/compare/v0.6.4...v0.6.5
[0.6.4]: https://github.com/refinedmods/refinedsites/compare/v0.6.3...v0.6.4
[0.6.3]: https://github.com/refinedmods/refinedsites/compare/v0.6.2...v0.6.3
[0.6.2]: https://github.com/refinedmods/refinedsites/compare/v0.6.1...v0.6.2
[0.6.1]: https://github.com/refinedmods/refinedsites/compare/v0.6.0...v0.6.1
[0.6.0]: https://github.com/refinedmods/refinedsites/compare/v0.5.2...v0.6.0
[0.5.2]: https://github.com/refinedmods/refinedsites/compare/v0.5.1...v0.5.2
[0.5.1]: https://github.com/refinedmods/refinedsites/compare/v0.5.0...v0.5.1
[0.5.0]: https://github.com/refinedmods/refinedsites/compare/v0.4.1...v0.5.0
[0.4.1]: https://github.com/refinedmods/refinedsites/compare/v0.4.0...v0.4.1
[0.4.0]: https://github.com/refinedmods/refinedsites/compare/v0.3.0...v0.4.0
[0.3.0]: https://github.com/refinedmods/refinedsites/compare/v0.2.3...v0.3.0
[0.2.3]: https://github.com/refinedmods/refinedsites/compare/v0.2.2...v0.2.3
[0.2.2]: https://github.com/refinedmods/refinedsites/compare/v0.2.1...v0.2.2
[0.2.1]: https://github.com/refinedmods/refinedsites/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/refinedmods/refinedsites/compare/v0.1.2...v0.2.0
[0.1.2]: https://github.com/refinedmods/refinedsites/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/refinedmods/refinedsites/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/refinedmods/refinedsites/compare/32dcd996fc886487d1de05db803bb4e3e1bda6cd...v0.1.0
