"""Build the static wiki with Python and Mistune 3."""

import re
from pathlib import Path

import mistune


class WikiRenderer(mistune.HTMLRenderer):
    def heading(self, text, level, **attrs):
        slug = re.sub("[^a-z0-9-]", "", text.lower().replace(" ", "-"))
        return super().heading(text, 3, id=slug)


render = mistune.create_markdown(renderer=WikiRenderer())
root = Path(__file__).resolve().parents[1]
parts = [
    """<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>BlockMemory wiki | Stimmie</title>
  <link rel="icon" href="logo.png">
  <link rel="stylesheet" href="style.css">
</head>
<body>
  <header><a href="./">BlockMemory</a><a href="https://github.com/smmariquit/block-memory">GitHub</a></header>
  <main class="wiki">"""
]
for page in ["Home", "Installation", "Behavior", "Troubleshooting"]:
    source = (root / "wiki" / f"{page}.md").read_text()
    source = re.sub(
        r"\((\w+)\.md(?:#([\w-]+))?\)", lambda m: "(#" + (m[2] or m[1]) + ")", source
    )
    title, body = source.split("\n", 1)
    heading = "h1" if page == "Home" else "h2"
    label = "BlockMemory wiki" if page == "Home" else title.removeprefix("# ")
    html = render(body)
    parts.append(
        f'<section id="{page}"><{heading}>{label}</{heading}><div>{html}</div></section>'
    )
parts.append("""  </main>
  <footer><a href="#Home">Back to top</a><a href="./">Download page</a></footer>
</body>
</html>""")
(root / "docs/wiki.html").write_text("\n".join(parts) + "\n")
