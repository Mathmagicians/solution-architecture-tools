#!/usr/bin/env bash
# The facts of a repository to retire, a Markdown row per repository, read from clones and az.
#
#   scripts/retire-facts.sh [--not-a-person <regex>] [--organization <url>] <project folder> <configurations> <repository>...
#
# <project folder> is named as the project of Azure DevOps and holds a working clone per repository, <name>,
# for its files, and a bare clone with the full history beside it, <name>.git, for its history, else the
# working clone serves both. <configurations> is the repository of the folder holding components/, archive/
# and releases/. A commit whose "author | subject" matches --not-a-person is no commit by a person. With
# --organization, az reads the pipelines and their runs.
set -uo pipefail

not_a_person='Build Service|[Rr]enovate|\[bot\]|NO_CI|skip.ci'
organization=""
while [[ "${1:-}" == --* ]]; do
    case "$1" in
        --not-a-person) not_a_person="$2" ;;
        --organization) organization="$2" ;;
        *) break ;;
    esac
    shift 2
done
if (($# < 3)); then
    sed -n '2,10p' "$0" | sed 's/^# \{0,1\}//' >&2
    exit 1
fi
project="${1%/}"
configurations="$2"
shift 2

# A bare clone made with --filter=blob:none fetches each file it shows over the network: files are read from
# the working clone, and only the history from the bare one.
files_of() { [[ -e "$project/$1/.git" ]] && echo "$project/$1"; }
history_of() { if [[ -d "$project/$1.git" ]]; then echo "$project/$1.git"; else files_of "$1"; fi; }

cfg_files=$(files_of "$configurations") || { echo "no working clone of $configurations in $project" >&2; exit 1; }
cfg_history=$(history_of "$configurations")
cfg() { git -C "$cfg_files" "$@"; }

# The folder of components knows a repository by its name, without the marks of deprecation.
component_of() { sed -E 's/^z+(\(deprecated\)|dep[a-z]*-)//' <<<"$1"; }

joined() { paste -sd ';' - | sed 's/;/; /g'; }

branches() {
    local history="$1" refs person
    refs=$(git -C "$history" for-each-ref --sort=-committerdate \
        --format='%(refname:lstrip=2)@%(objectname:short) %(committerdate:short) %(subject)' \
        refs/heads refs/remotes | grep -v '^origin/HEAD@' | sed -E 's/^origin\///' | sort -u -t@ -k1,1 |
        cut -c1-60 | joined)
    person=$(git -C "$history" log --all --format='%h %cs %an | %s' |
        grep -Ev "$not_a_person" | head -1 | cut -d' ' -f1,2)
    echo "${refs:-no branches}; last by a person ${person:-none}"
}

# az.cmd on Windows passes its arguments through cmd.exe, which breaks a name with parentheses: the Python
# that az names as its own is called in its place.
az_python=""
if [[ -n "$organization" && "$(uname -s)" == MINGW* ]]; then
    az_python=$(az --version 2>/dev/null | sed -nE "s/^Python location '(.*)'.*/\1/p" | tr -d '\r')
fi
az_cli() {
    if [[ -n "$az_python" ]]; then
        AZURE_EXTENSION_USE_DYNAMIC_INSTALL=no "$az_python" -IBm azure.cli "$@"
    else
        AZURE_EXTENSION_USE_DYNAMIC_INSTALL=no az "$@"
    fi
}

# A push to a template repository starts a run of every pipeline that extends it, on the template's branch:
# a cancelled run on a branch the repository does not have is counted apart.
runs() {
    local repository="$1" history="$2" id branches out=""
    [[ -z "$organization" ]] && { echo "not read, no --organization"; return; }
    branches=$(git -C "$history" for-each-ref --format='%(refname:lstrip=-1)' refs/heads refs/remotes | sort -u | paste -sd'|' -)
    for id in $(az_cli pipelines list --organization "$organization" --project "$(basename "$project")" \
        --repository "$repository" --repository-type tfsgit --query '[].id' -o tsv 2>/dev/null |
        tr -d '\r' | grep -E '^[0-9]+$'); do
        out+="$id: "$(az_cli pipelines runs list --organization "$organization" --project "$(basename "$project")" \
            --pipeline-ids "$id" --top 1000 --query '[].[id,result,finishTime,sourceBranch,reason]' -o tsv 2>/dev/null |
            tr -d '\r' | awk -F'\t' -v own="^refs/heads/(${branches:-none})$" '
                {n++} $2=="succeeded" {ok++; if (!last) last=$1" "substr($3,1,10)" "$4}
                $5=="individualCI" && $2=="canceled" && $4 !~ own {template++}
                END {printf "%d runs, %d succeeded, %d cancelled on a branch not in the repository", n, ok, template
                     if (last) printf "; last ok %s", last}' | sed 's|refs/heads/||')"; "
    done
    echo "${out:-no pipeline}" | sed 's/; $//'
}

pipeline() {
    local files="$1" file lines out=""
    for file in $(git -C "$files" ls-files | grep -Ei '(^|/)[^/]*pipelines?[^/]*\.ya?ml$'); do
        lines=$(grep -E '^\s*(-\s*)?(template|ref|name|runCd):' "$files/$file" | sed -E 's/^\s*(-\s*)?//' | joined)
        out+="$file: $lines. "
    done
    echo "${out:-no pipeline file}"
}

# The components a repository stands for: its own, and a repository of its project that its pipeline names,
# where it delivers.
targets() {
    local files="$1" component="$2"
    {
        echo "$component"
        git -C "$files" ls-files | grep -Ei '(^|/)[^/]*pipelines?[^/]*\.ya?ml$' | while read -r file; do
            sed -nE "s|^\s*(-\s*)?name:\s*['\"]?$(basename "$project")/([^'\" ]+).*|\2|p" "$files/$file"
        done | while read -r name; do component_of "$name"; done
    } | sort -u
}

# An archive entry that names a target, by its folder or by its content, with the commit that moved it there.
archived() {
    local target entry
    for target in "$@"; do
        compgen -G "$cfg_files/archive/$target*" | sed "s|^$cfg_files/||"
        cfg grep -l -E "(appName|name|releaseName):\s*['\"]?$target['\"]?\s*$" -- archive | cut -d/ -f1,2
    done | sort -u | while read -r entry; do
        echo "$entry, archived $(git -C "$cfg_history" log -1 --diff-filter=AR --format='%h %cs' -- "$entry")"
    done
}

configured() {
    local component="$1" target_list="$2" deleted entries out=""
    if [[ -e "$cfg_files/components/$component" ]]; then
        out+="components/$component, $(git -C "$cfg_history" log -1 --format='%h %cs' -- "components/$component"); "
    fi
    entries=$(archived $target_list | joined)
    [[ -n "$entries" ]] && out+="$entries; "
    if [[ -z "$out" ]]; then
        deleted=$(git -C "$cfg_history" log -1 --diff-filter=D --format='%h %cs' -- "components/$component")
        out="${deleted:+components/$component deleted $deleted; }"
    fi
    out+=$(cfg grep -n -w "appName: $component" -- components archive |
        grep -v "^components/$component/\|^archive/$component" | cut -d: -f1,2 | joined)
    out=$(sed 's/; $//' <<<"$out")
    echo "${out:-absent}"
}

released() {
    local found
    found=$(cfg grep -l -w "$1" -- releases | joined)
    echo "${found:-absent}"
}

image() {
    local files="$1" docker="" artifact=""
    [[ -e "$files/Dockerfile" ]] && docker="Dockerfile; "
    [[ -e "$files/pom.xml" ]] && artifact=$(awk '/<parent>/{p=1} /<\/parent>/{p=0; next}
        /<(properties|dependencies|dependencyManagement|build|modules)>/ {exit}
        !p && /<(groupId|artifactId|version)>/ {gsub(/.*<[a-zA-Z]+>|<\/.*/, ""); v[++n]=$0 " (pom.xml:" NR ")"}
        END {s=v[1]; for (i=2;i<=n;i++) s=s", "v[i]; print s}' "$files/pom.xml")
    echo "${docker}${artifact:+artifact $artifact}" | sed 's/; $//;s/^$/none/'
}

# A Streams id, a database, or a topic the repository names, where the running components name it too. A
# placeholder of a name, ${application.name}, is the component; another, ${env.deployment}, matches one word.
shared() {
    local files="$1" component="$2" file line value pattern hits out=""
    for file in $(git -C "$files" ls-files | grep -E 'src/main/resources/application[^/]*\.ya?ml$'); do
        while IFS=: read -r line value; do
            value=$(tr -d "\"' " <<<"$value")
            (($(sed -E 's/\$\{[^}]*\}//g' <<<"$value" | wc -c) < 9)) && continue
            pattern=$(sed -E "s/\\$\\{[^}]*name\\}/$component/g; s/\\$\\{[^}]*\\}/@/g; s/\\./\\\\./g; s/@/[A-Za-z0-9_]+/g" <<<"$value")
            hits=$(cfg grep -n -E "$pattern" -- components releases | cut -d: -f1,2 | head -3 | joined)
            [[ -n "$hits" ]] && out+="$value ($file:$line) = $hits; "
        done < <(grep -nE '^\s*((application-id|database|topic[a-zA-Z-]*|to|from):\s*\S|-\s*"?[a-z0-9$])' "$files/$file" |
            sed -E 's/^([0-9]+):\s*(-\s*|[a-zA-Z-]+:\s*)/\1:/')
    done
    echo "${out:-none found}" | sed 's/; $//'
}

dependents() {
    local repository="$1" component="$2" clone found=""
    for clone in "$project"/*/; do
        clone="${clone%/}"
        [[ "$clone" == *.git || "$(basename "$clone")" == "$repository" || ! -e "$clone/.git" ]] && continue
        found+=$(git -C "$clone" grep -l -w -e "$component" -- '*pom.xml' '*build.gradle' '*package.json' \
            '*pipeline*.yml' | sed "s|^|$(basename "$clone")/|" | head -3 | sed 's/$/; /' | tr -d '\n')
    done
    found+=$(cfg grep -n -w "$component" -- components | grep -v "^components/$component/" | grep -v 'appName:' |
        cut -d: -f1,2 | head -5 | sed 's/$/; /' | tr -d '\n')
    found=$(sed 's/; $//' <<<"$found")
    echo "${found:-none}"
}

owner() {
    local found
    found=$(git -C "$1" ls-files | grep -E '(^|/)CODEOWNERS$' | head -1)
    echo "${found:-not in the repository}"
}

verdict() {
    local component="$1" target_list="$2"
    if [[ $(released "$component") != absent ]]; then echo "running"
    elif [[ -e "$cfg_files/components/$component" ]]; then echo "configured, not released"
    elif [[ -n $(archived $target_list) ]]; then echo "archived"
    else echo "no deploy found"
    fi
}

echo "| Repository | Branches, last commit | Pipeline runs | Pipeline file and template | configurations | Releases | Builds image | Shared infrastructure | Dependents | Owner | Verdict |"
echo "|---|---|---|---|---|---|---|---|---|---|---|"
for repository in "$@"; do
    files=$(files_of "$repository")
    history=$(history_of "$repository")
    if [[ -z "$files" ]]; then
        echo "| $repository | no working clone in $project | | | | | | | | | |"
        continue
    fi
    component=$(component_of "$repository")
    target_list=$(targets "$files" "$component" | paste -sd' ' -)
    echo "| $repository | $(branches "$history") | $(runs "$repository" "$history") | $(pipeline "$files") |" \
        "$(configured "$component" "$target_list") | $(released "$component") | $(image "$files") |" \
        "$(shared "$files" "$component") | $(dependents "$repository" "$component") | $(owner "$files") |" \
        "$(verdict "$component" "$target_list") |"
done
