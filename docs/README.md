# Spatial Ingredients Documentation

This documentation project is built using [MkDocs](https://www.mkdocs.org/#).  
The pages are in `content`.


## Running in Gradle

Run `./gradlew mkdocsServe` and click the link it gives you. The pages update automatically when you save a file.

`./gradlew mkdocsBuild` builds the documentation in `docs/site`.


## Running manually

Run all commands from this section inside the `docs` folder.

```bash
python3 -m venv .venv
source .venv/bin/activate # Windows: .venv\Scripts\activate
pip install -r requirements.txt
mkdocs serve
```


## MkDocs Plugins

- https://squidfunk.github.io/mkdocs-material/
- https://github.com/lukasgeiter/mkdocs-awesome-pages-plugin


## Deployment

Changes to `docs` on the `main` branch are deployed automatically to the `gh-pages` branch through Github Actions,
using `mkdocs gh-deploy`. Don't edit that branch by hand, as every deployment overwrites it.
