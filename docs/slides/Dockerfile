# The toolchain of the decks: Node, the packages of the lockfile, and the Chromium the export prints with. The tag
# is the playwright-chromium version of package.json, so the package finds its browser in the image.
# The base is named by its tag and the digest of that tag, and a bump changes both.
# the registry of the base image: Microsoft's, or the mirror MCR names, with its trailing slash
ARG MCR=mcr.microsoft.com/
FROM ${MCR}playwright:v1.64.1-noble@sha256:2f05f8a734509a7b3f26a912639488ee08f58a7b292d14d62271bcff9038768f
# who plays the decks, a user and a group by their numbers: the tool names the owner of the folders Slidev writes
# into, so what it writes there is theirs and nothing is root's
ARG OWNER=1000:1000
WORKDIR /slides
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund && chown -R "${OWNER}" /slides
# a home anyone may write: the user is a number, and has no home of their own in the image
ENV HOME=/tmp
USER ${OWNER}
ENTRYPOINT ["npx", "--no-install", "slidev"]
