#!/usr/bin/env bash
# agent.sh – Local agent pipeline for m321_coffee_shop
# Compatible with macOS Bash 3.2 and Git Bash (Windows).
set -euo pipefail

# ---------------------------------------------------------------------------
# Global variables
# ---------------------------------------------------------------------------
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
AGENT_DIR="$SCRIPT_DIR/.agent"
PROMPTS_DIR="$AGENT_DIR/prompts"
RUNS_DIR="$AGENT_DIR/runs"
AUFGABE_FILE="$AGENT_DIR/aufgabe.md"
ARCHITEKTUR_FILE="$SCRIPT_DIR/docs/architektur.md"
DRY_RUN=false

# Portable SHA command (macOS: shasum, Git Bash/Windows: sha1sum)
if command -v shasum >/dev/null 2>&1; then
  SHA_CMD="shasum"
elif command -v sha1sum >/dev/null 2>&1; then
  SHA_CMD="sha1sum"
else
  SHA_CMD=""
fi

# Portable Python (macOS: python3, Windows: possibly python)
if command -v python3 >/dev/null 2>&1; then
  PYTHON_CMD="python3"
elif command -v python >/dev/null 2>&1; then
  PYTHON_CMD="python"
else
  PYTHON_CMD=""
fi

# ---------------------------------------------------------------------------
# Colors (only when terminal)
# ---------------------------------------------------------------------------
if [ -t 1 ]; then
  GREEN='\033[0;32m'; RED='\033[0;31m'; YELLOW='\033[1;33m'
  CYAN='\033[0;36m'; BOLD='\033[1m'; NC='\033[0m'
else
  GREEN=''; RED=''; YELLOW=''; CYAN=''; BOLD=''; NC=''
fi

# ---------------------------------------------------------------------------
# Helper functions
# ---------------------------------------------------------------------------
info()  { printf "%b[INFO]%b  %s\n" "$GREEN" "$NC" "$1"; }
warn()  { printf "%b[WARN]%b  %s\n" "$YELLOW" "$NC" "$1"; }
err()   { printf "%b[ERROR]%b %s\n" "$RED" "$NC" "$1" >&2; }
die()   { err "$1"; exit 1; }
step()  { printf "%b[STEP]%b %s\n" "$CYAN" "$NC" "$1"; }

confirm() {
  local msg="$1"
  local answer
  printf "%b%s [y/n]%b " "$BOLD" "$msg" "$NC"
  read -r answer
  case "$answer" in
    y|Y|yes|Yes|YES) return 0 ;;
    *) return 1 ;;
  esac
}

prompt_input() {
  local msg="$1"
  local var_name="$2"
  local default="${3:-}"
  if [ -n "$default" ]; then
    printf "%b%s%b [%s]: " "$BOLD" "$msg" "$NC" "$default"
  else
    printf "%b%s%b: " "$BOLD" "$msg" "$NC"
  fi
  read -r REPLY
  if [ -z "$REPLY" ] && [ -n "$default" ]; then
    REPLY="$default"
  fi
  eval "$var_name=\$REPLY"
}

# ---------------------------------------------------------------------------
# Fill placeholders in prompt template (handles multiline values)
# ---------------------------------------------------------------------------
fill_template() {
  local template_file="$1"

  # Export all placeholder values so the python/awk helper can read them
  # Use a simple loop: read template, replace each {{KEY}} with its value
  if [ -n "$PYTHON_CMD" ]; then
    TPL_ISSUE_NR="${ISSUE_NR:-}" \
    TPL_ISSUE_TITEL="${ISSUE_TITEL:-}" \
    TPL_ISSUE_BODY="${ISSUE_BODY:-}" \
    TPL_AUFGABE="${AUFGABE:-}" \
    TPL_ARCHITEKTUR="${ARCHITEKTUR:-}" \
    TPL_KLAERUNG="${KLAERUNG:-}" \
    TPL_PLAN="${PLAN:-}" \
    TPL_ZUSATZ="${ZUSATZ:-}" \
    TPL_FRAGE="${FRAGE:-}" \
    $PYTHON_CMD -c "
import os, sys
t = open(sys.argv[1]).read()
m = {
  '{{ISSUE_NR}}': os.environ.get('TPL_ISSUE_NR',''),
  '{{ISSUE_TITEL}}': os.environ.get('TPL_ISSUE_TITEL',''),
  '{{ISSUE_BODY}}': os.environ.get('TPL_ISSUE_BODY',''),
  '{{AUFGABE}}': os.environ.get('TPL_AUFGABE',''),
  '{{ARCHITEKTUR}}': os.environ.get('TPL_ARCHITEKTUR',''),
  '{{KLAERUNG}}': os.environ.get('TPL_KLAERUNG',''),
  '{{PLAN}}': os.environ.get('TPL_PLAN',''),
  '{{ZUSATZ}}': os.environ.get('TPL_ZUSATZ',''),
  '{{FRAGE}}': os.environ.get('TPL_FRAGE',''),
}
for k,v in m.items():
  t = t.replace(k, v)
sys.stdout.write(t)
" "$template_file"
  else
    # Fallback: simple sed for single-line values only
    local content
    content="$(cat "$template_file")"
    content="$(printf '%s' "$content" | sed "s|{{ISSUE_NR}}|${ISSUE_NR:-}|g")"
    content="$(printf '%s' "$content" | sed "s|{{ISSUE_TITEL}}|${ISSUE_TITEL:-}|g")"
    printf '%s' "$content"
  fi
}

# ---------------------------------------------------------------------------
# Run Claude (with agent)
# ---------------------------------------------------------------------------
run_claude() {
  local agent_name="$1"
  local prompt="$2"

  if $DRY_RUN; then
    info "[DRY-RUN] would run: claude -p --agent $agent_name"
    info "[DRY-RUN] prompt length: $(printf '%s' "$prompt" | wc -c | tr -d ' ') chars"
    echo "(dry run: no AI response)"
    return 0
  fi

  local allowed_tools
  case "$agent_name" in
    scaffolder|test-writer|helper-write)
      allowed_tools="Write,Edit,Read,Grep,Glob" ;;
    helper)
      allowed_tools="Read,Grep,Glob,Bash" ;;
    *)
      allowed_tools="Read,Grep,Glob" ;;
  esac
  claude -p --agent "$agent_name" --allowedTools "$allowed_tools" -- "$prompt"
}

# ---------------------------------------------------------------------------
# Maven commands (auto-detects multi-module)
# ---------------------------------------------------------------------------
detect_multimodule() {
  if grep -q '<modules>' "$SCRIPT_DIR/pom.xml" 2>/dev/null; then
    return 0
  fi
  return 1
}

run_mvn_tests() {
  local modul="${1:-}"
  if [ -n "$modul" ] && detect_multimodule; then
    "$SCRIPT_DIR/mvnw" -q -pl "$modul" test
  else
    "$SCRIPT_DIR/mvnw" -q test
  fi
}

run_mvn_all_tests() {
  if detect_multimodule; then
    "$SCRIPT_DIR/mvnw" -q verify
  else
    "$SCRIPT_DIR/mvnw" -q test
  fi
}

# ---------------------------------------------------------------------------
# Load issue from GitHub
# ---------------------------------------------------------------------------
load_issue() {
  local nr="$1"
  ISSUE_NR="$nr"

  if $DRY_RUN; then
    info "[DRY-RUN] gh issue view $nr --json title,body,labels"
    ISSUE_TITEL="(dry-run-title)"
    ISSUE_BODY="(dry-run-body)"
    ISSUE_LABELS=""
    ISSUE_BRANCH=""
    return 0
  fi

  local json
  json="$(gh issue view "$nr" --json title,body,labels)" || die "Could not read issue #$nr."

  if [ -n "$PYTHON_CMD" ]; then
    ISSUE_TITEL="$(printf '%s' "$json" | $PYTHON_CMD -c "import sys,json; print(json.load(sys.stdin).get('title',''))")"
    ISSUE_BODY="$(printf '%s' "$json" | $PYTHON_CMD -c "import sys,json; print(json.load(sys.stdin).get('body',''))")"
    ISSUE_LABELS="$(printf '%s' "$json" | $PYTHON_CMD -c "import sys,json; print(' '.join(l['name'] for l in json.load(sys.stdin).get('labels',[])))")"
  else
    ISSUE_TITEL="$(printf '%s' "$json" | sed -n 's/.*"title":"\([^"]*\)".*/\1/p')"
    ISSUE_BODY="$(printf '%s' "$json")"
    ISSUE_LABELS=""
  fi

  # Read branch from issue body (## Branch section)
  ISSUE_BRANCH="$(printf '%s' "$ISSUE_BODY" | sed -n '/^## Branch/,/^##/{/^## Branch/d;/^##/d;p;}' | sed 's/^[`[:space:]]*//' | sed 's/[`[:space:]]*$//' | head -1)"
}

# ---------------------------------------------------------------------------
# Load context files
# ---------------------------------------------------------------------------
load_context() {
  AUFGABE=""
  if [ -f "$AUFGABE_FILE" ]; then
    AUFGABE="$(cat "$AUFGABE_FILE")"
  fi

  ARCHITEKTUR=""
  if [ -f "$ARCHITEKTUR_FILE" ]; then
    ARCHITEKTUR="$(cat "$ARCHITEKTUR_FILE")"
  fi
}

# ---------------------------------------------------------------------------
# SHA checksum of test files
# ---------------------------------------------------------------------------
compute_test_sha() {
  local run_dir="$1"
  local prefix="${2:-}"
  if [ -z "$SHA_CMD" ]; then
    warn "No SHA command available, skipping checksum."
    return 0
  fi
  git diff --name-only HEAD -- "${prefix}src/test/" 2>/dev/null | sort | while read -r f; do
    if [ -f "$f" ]; then
      $SHA_CMD "$f"
    fi
  done > "$run_dir/tests.sha"

  # If no changes via diff, check last commit
  if [ ! -s "$run_dir/tests.sha" ]; then
    git diff --name-only HEAD~1 HEAD -- "${prefix}src/test/" 2>/dev/null | sort | while read -r f; do
      if [ -f "$f" ]; then
        $SHA_CMD "$f"
      fi
    done > "$run_dir/tests.sha"
  fi
}

verify_test_sha() {
  local run_dir="$1"
  if [ -z "$SHA_CMD" ]; then
    warn "No SHA command available, skipping verification."
    return 1
  fi
  if [ ! -f "$run_dir/tests.sha" ]; then
    warn "No checksum file found in $run_dir"
    return 1
  fi
  if ! $SHA_CMD -c "$run_dir/tests.sha" > /dev/null 2>&1; then
    return 1
  fi
  return 0
}

# ---------------------------------------------------------------------------
# Owner/repo from git remote
# ---------------------------------------------------------------------------
get_owner_repo() {
  local url
  url="$(git remote get-url origin 2>/dev/null)" || die "No git remote 'origin' found."
  printf '%s' "$url" | sed 's|.*github\.com[:/]\(.*\)\.git$|\1|' | sed 's|.*github\.com[:/]\(.*\)$|\1|'
}

# ===========================================================================
# COMMANDS
# ===========================================================================

# ---------------------------------------------------------------------------
# init
# ---------------------------------------------------------------------------
cmd_init() {
  step "Checking prerequisites"

  local ok=true
  command -v git >/dev/null 2>&1 || { err "git not found"; ok=false; }
  command -v gh >/dev/null 2>&1  || { err "gh not found"; ok=false; }
  command -v claude >/dev/null 2>&1 || { err "claude not found"; ok=false; }
  [ -x "$SCRIPT_DIR/mvnw" ] || { err "Maven wrapper (mvnw) not found or not executable"; ok=false; }

  if ! git config user.name >/dev/null 2>&1 || [ -z "$(git config user.name)" ]; then
    err "git config user.name is not set"
    ok=false
  fi
  if ! git config user.email >/dev/null 2>&1 || [ -z "$(git config user.email)" ]; then
    err "git config user.email is not set"
    ok=false
  fi

  if ! gh auth status >/dev/null 2>&1; then
    err "gh is not logged in (run: gh auth login)"
    ok=false
  fi

  if ! $ok; then
    die "Prerequisites not met. Fix the issues above and retry."
  fi

  info "All prerequisites met."

  mkdir -p "$PROMPTS_DIR" "$RUNS_DIR"

  if [ ! -f "$AUFGABE_FILE" ]; then
    cat > "$AUFGABE_FILE" << 'AUFGABE_EOF'
# Aufgabenstellung (Teil 3)

> Diese Datei ist nicht im Git.
> Fuege hier den relevanten Teil der Aufgabenstellung ein.
> Quelle: bbw.iliraga.ch/321/assignments/12-projekt-shop.html (Teil 3)
AUFGABE_EOF
    warn "Created .agent/aufgabe.md – please paste the assignment content."
  else
    info ".agent/aufgabe.md already exists."
  fi

  info "Initialization complete."
}

# ---------------------------------------------------------------------------
# start <issue-nr> <extra-prompt> <short>
# ---------------------------------------------------------------------------
cmd_start() {
  local nr="$1"
  local zusatz_prompt="$2"
  local kurz="$3"

  local run_dir="$RUNS_DIR/issue-$nr"
  mkdir -p "$run_dir"
  KLAERUNG=""
  PLAN=""

  # 1. Read issue
  step "1/12 Reading issue #$nr"
  load_issue "$nr"
  load_context
  info "Issue: $ISSUE_TITEL"

  # Check labels for short variant
  case "$ISSUE_LABELS" in
    *doku*|*infra*) kurz=true; info "Label doku/infra detected, using short variant." ;;
  esac

  ZUSATZ=""
  if [ -n "$zusatz_prompt" ]; then
    ZUSATZ="### Zusatz-Prompt
$zusatz_prompt"
  fi

  # 2. Clarification
  local prompt
  local klaerung_text=""

  if [ -f "$run_dir/klaerung.md" ] && [ -f "$run_dir/plan.md" ]; then
    info "Found existing clarification and plan from previous run."
    if confirm "Resume with existing plan?"; then
      step "2/12 Clarification round (reused)"
      klaerung_text="$(cat "$run_dir/klaerung.md")"
      KLAERUNG="$klaerung_text"
      step "3/12 Creating plan (reused)"
      PLAN="$(cat "$run_dir/plan.md")"
      info "Resuming from step 4."
    else
      info "Starting fresh. Removing old run data."
      rm -f "$run_dir/klaerung.md" "$run_dir/plan.md"
    fi
  fi

  if [ -z "$KLAERUNG" ]; then
    step "2/12 Clarification round"
    prompt="$(fill_template "$PROMPTS_DIR/klaerung.md")"
    local ai_response
    ai_response="$(run_claude planner "$prompt")"
    printf "\n%s\n\n" "$ai_response"

    local no_questions
    no_questions="$(echo "$ai_response" | grep -ci "keine rueckfragen" || true)"
    no_questions="$(echo "$no_questions" | tr -d '[:space:]')"
    if [ "${no_questions:-0}" -gt 0 ] 2>/dev/null; then
      info "No clarification questions from AI."
      klaerung_text="Keine Rueckfragen."
    else
      info "Please answer the clarification questions:"
      local q_num=1
      local all_qa=""
      while [ $q_num -le 5 ]; do
        local question
        question="$(printf '%s' "$ai_response" | grep "^${q_num}[\.\)]" || true)"
        if [ -z "$question" ]; then
          break
        fi
        printf "\n%bQ%d:%b %s\n" "$BOLD" "$q_num" "$NC" "$question"
        local answer
        prompt_input "Your answer" answer
        all_qa="${all_qa}
Q${q_num}: ${question}
A${q_num}: ${answer}
"
        q_num=$((q_num + 1))
      done
      klaerung_text="$all_qa"
    fi

    printf '%s\n' "$klaerung_text" > "$run_dir/klaerung.md"
    KLAERUNG="$klaerung_text"
  fi

  if [ -z "$PLAN" ]; then
    # 3. Plan
    step "3/12 Creating plan"
    prompt="$(fill_template "$PROMPTS_DIR/plan.md")"
    local plan_text
    plan_text="$(run_claude planner "$prompt")"
    printf "\n%s\n\n" "$plan_text"

    while true; do
      if confirm "Approve plan?"; then
        break
      fi
      local feedback
      prompt_input "Feedback for new plan" feedback
      KLAERUNG="${KLAERUNG}
Plan feedback: ${feedback}"
      prompt="$(fill_template "$PROMPTS_DIR/plan.md")"
      plan_text="$(run_claude planner "$prompt")"
      printf "\n%s\n\n" "$plan_text"
    done

    printf '%s\n' "$plan_text" > "$run_dir/plan.md"
    PLAN="$plan_text"
  fi

  # 4. Branch
  step "4/12 Checking branch"
  local current_branch
  current_branch="$(git branch --show-current)"
  local target_branch="${ISSUE_BRANCH:-}"

  if [ -n "$target_branch" ]; then
    if [ "$current_branch" = "$target_branch" ]; then
      info "Already on branch $target_branch"
    else
      if $DRY_RUN; then
        info "[DRY-RUN] git checkout $target_branch"
      else
        if git show-ref --verify --quiet "refs/heads/$target_branch" 2>/dev/null; then
          git checkout "$target_branch"
        else
          git checkout -b "$target_branch"
        fi
        info "Switched to branch: $target_branch"
      fi
    fi
  else
    case "$current_branch" in
      feature/*|docs/*|fix/*)
        info "Already on branch $current_branch"
        ;;
      *)
        local prefix="feature"
        case "$ISSUE_LABELS" in
          *doku*) prefix="docs" ;;
          *bug*|*fehler*|*Fehler*) prefix="fix" ;;
        esac
        local slug
        slug="$(printf '%s' "$ISSUE_TITEL" | tr '[:upper:]' '[:lower:]' | sed 's/[^a-z0-9]/-/g' | sed 's/--*/-/g' | sed 's/^-//' | sed 's/-$//' | cut -c1-40)"
        local branch_name
        prompt_input "Branch name" branch_name "${prefix}/${slug}"
        case "$branch_name" in
          abgabe/*|abgabe) die "abgabe/ branches are not created automatically." ;;
        esac
        if $DRY_RUN; then
          info "[DRY-RUN] git checkout -b $branch_name"
        else
          git checkout -b "$branch_name"
          info "Created branch: $branch_name"
        fi
        ;;
    esac
  fi

  # 5. Short variant?
  if $kurz; then
    info "Short variant: implement changes manually, then run:"
    info "  ./agent.sh --commit --short"
    echo "kurz" > "$run_dir/status"
    return 0
  fi

  # 6. Template
  step "5/12 Creating template (AI)"
  prompt="$(fill_template "$PROMPTS_DIR/template.md")"
  run_claude scaffolder "$prompt"
  info "Template created."

  # 7. Tests
  step "6/12 Creating unit tests (AI)"
  prompt="$(fill_template "$PROMPTS_DIR/tests.md")"
  local test_output
  test_output="$(run_claude test-writer "$prompt")"
  printf "\n%s\n\n" "$test_output"

  # 8. Review
  step "7/12 Review (AI)"
  local review_prompt="Halte dich an AGENTS.md.

Pruefe die aktuellen Aenderungen im Projekt:
- Issue #${ISSUE_NR}: ${ISSUE_TITEL}
- Plan: siehe .agent/runs/issue-${ISSUE_NR}/plan.md
- Pruefe: Jedes Akzeptanzkriterium hat einen Test, Assertions pruefen echtes Verhalten, TODOs verraten keine Loesung, genannte Namen existieren."
  local review_result
  review_result="$(run_claude reviewer "$review_prompt")"
  printf "\n%bReview result:%b\n%s\n\n" "$BOLD" "$NC" "$review_result"

  # 9. Check 1
  step "8/12 Check 1: review changes"
  if ! $DRY_RUN; then
    printf '\n%bChanged files:%b\n' "$BOLD" "$NC"
    git diff --stat
    printf '\n%bFull diff:%b\n' "$BOLD" "$NC"
    git diff
    printf "\n"
  else
    info "[DRY-RUN] git diff"
  fi

  while ! confirm "Template and assertions reviewed and OK?"; do
    local fix_feedback
    prompt_input "Feedback (passed to AI)" fix_feedback
    ZUSATZ="${ZUSATZ}
### Correction feedback
${fix_feedback}"

    step "Correcting template and tests (AI)"
    prompt="$(fill_template "$PROMPTS_DIR/template.md")"
    run_claude scaffolder "$prompt"
    prompt="$(fill_template "$PROMPTS_DIR/tests.md")"
    test_output="$(run_claude test-writer "$prompt")"
    printf "\n%s\n\n" "$test_output"

    if ! $DRY_RUN; then
      printf '\n%bChanged files:%b\n' "$BOLD" "$NC"
      git diff --stat
      printf '\n%bFull diff:%b\n' "$BOLD" "$NC"
      git diff
      printf "\n"
    fi
  done

  echo "check1-ok" > "$run_dir/status"

  # 10. Commit template
  step "9/12 Committing template"
  local modul=""
  if detect_multimodule; then
    prompt_input "Maven module for tests" modul
  fi
  echo "$modul" > "$run_dir/modul"

  local scope="${modul:-app}"
  local src_prefix=""
  if [ -n "$modul" ]; then
    src_prefix="$modul/"
  fi
  if $DRY_RUN; then
    info "[DRY-RUN] git add template files && git commit"
  else
    local f
    for f in "${src_prefix}src/main/" "${src_prefix}pom.xml" pom.xml; do
      if [ -e "$f" ]; then
        git add "$f"
      fi
    done
    if git diff --cached --quiet; then
      warn "No template files to commit."
    else
      git commit -m "chore($scope): add template with TODOs #$nr"
      info "Template committed."
    fi
  fi

  # 11. Check 2: tests must be red (assertion failures)
  step "10/12 Check 2: running tests (must be red)"
  if $DRY_RUN; then
    info "[DRY-RUN] ./mvnw test and check result"
  else
    if [ -d "${src_prefix}src/test/" ]; then
      git add "${src_prefix}src/test/"
    fi
    local test_exit=0
    local test_log
    test_log="$(run_mvn_tests "$modul" 2>&1)" || test_exit=$?

    if [ "$test_exit" -eq 0 ]; then
      die "Tests are green! They must fail with dummy implementation."
    fi

    local compile_match
    compile_match="$(echo "$test_log" | grep -ci "compilation failure\|cannot find symbol\|compile error" || true)"
    compile_match="$(echo "$compile_match" | tr -d '[:space:]')"
    if [ "${compile_match:-0}" -gt 0 ] 2>/dev/null; then
      printf "\n%s\n" "$test_log" | tail -30
      die "Compilation errors found. Tests must compile but assertions must fail."
    fi

    local red_count
    red_count="$(echo "$test_log" | grep -ci "AssertionFailedError\|AssertionError\|expected.*but was" || true)"
    red_count="$(echo "$red_count" | tr -d '[:space:]')"
    if [ "${red_count:-0}" -gt 0 ] 2>/dev/null; then
      info "Tests are red: $red_count assertion failures. Correct."
    else
      printf "\n%s\n" "$test_log" | tail -30
      warn "Tests failed but no assertion errors detected. Please review output."
      if ! confirm "Continue anyway?"; then
        die "Aborted."
      fi
    fi
  fi

  echo "check2-ok" >> "$run_dir/status"

  # 12. Checksum
  step "11/12 Saving test file checksums"
  if $DRY_RUN; then
    info "[DRY-RUN] compute checksums -> $run_dir/tests.sha"
  else
    compute_test_sha "$run_dir" "$src_prefix"
    info "Checksums saved."
  fi

  # 13. Commit tests
  step "12/12 Committing tests"
  if $DRY_RUN; then
    info "[DRY-RUN] git add ${src_prefix}src/test/ && git commit"
  else
    if [ -d "${src_prefix}src/test/" ]; then
      git add "${src_prefix}src/test/"
    fi
    if git diff --cached --quiet; then
      warn "No test files to commit."
    else
      git commit -m "test($scope): add unit tests (red) #$nr"
      info "Tests committed."
    fi
  fi

  info "Done. Template and tests are committed. Next steps:"
  info "  ./agent.sh --help              – get help with implementation"
  info "  ./agent.sh --commit            – finalize (tests, counter-check, commit)"
}

# ---------------------------------------------------------------------------
# help <issue-nr> <extra-prompt> <write>
# ---------------------------------------------------------------------------
cmd_help() {
  local nr="$1"
  local frage="$2"
  local schreiben="$3"

  local run_dir="$RUNS_DIR/issue-$nr"

  load_issue "$nr"
  load_context

  KLAERUNG=""
  if [ -f "$run_dir/klaerung.md" ]; then
    KLAERUNG="$(cat "$run_dir/klaerung.md")"
  fi

  PLAN=""
  if [ -f "$run_dir/plan.md" ]; then
    PLAN="$(cat "$run_dir/plan.md")"
  fi

  ZUSATZ=""
  FRAGE="${frage:-Ich brauche Hilfe bei der Implementierung.}"

  local prompt
  prompt="$(fill_template "$PROMPTS_DIR/hilfe.md")"

  local agent_name="helper"
  if $schreiben; then
    agent_name="helper-write"
  fi

  if $DRY_RUN; then
    info "[DRY-RUN] interactive Claude session with agent '$agent_name'"
    info "[DRY-RUN] prompt length: $(printf '%s' "$prompt" | wc -c | tr -d ' ') chars"
    return 0
  fi

  info "Starting help session (agent: $agent_name). Exit with /exit or Ctrl+C."
  claude --agent "$agent_name" --append-system-prompt "$prompt"
}

# ---------------------------------------------------------------------------
# commit <issue-nr> <short>
# ---------------------------------------------------------------------------
cmd_commit() {
  local nr="$1"
  local kurz="$2"

  local run_dir="$RUNS_DIR/issue-$nr"
  local modul=""
  if [ -f "$run_dir/modul" ]; then
    modul="$(cat "$run_dir/modul")"
  fi
  local src_prefix=""
  if [ -n "$modul" ]; then
    src_prefix="$modul/"
  fi

  # 1. Tests must be green
  step "1/5 Running tests (must be green)"
  if $DRY_RUN; then
    info "[DRY-RUN] ./mvnw test"
  else
    if ! run_mvn_tests "$modul" 2>&1; then
      die "Tests are not green. Finish the implementation first."
    fi
    info "Tests are green."
  fi

  # 2. Verify test checksums
  step "2/5 Verifying test file checksums"
  if $DRY_RUN; then
    info "[DRY-RUN] compare checksums"
  elif [ -f "$run_dir/tests.sha" ]; then
    if ! verify_test_sha "$run_dir"; then
      warn "Test files have changed since Check 2!"
      local begruendung
      prompt_input "Reason for test changes" begruendung
      echo "Reason: $begruendung" >> "$run_dir/testaenderung.md"
    else
      info "Checksums match."
    fi
  else
    warn "No checksum file found (skipped)."
  fi

  # 3. Counter-check (not for --kurz)
  if ! $kurz; then
    step "3/5 Counter-check"
    if $DRY_RUN; then
      info "[DRY-RUN] break logic, tests red, revert, tests green"
    else
      local pre_diff
      pre_diff="$(git diff)"

      info "Now intentionally break a piece of logic (e.g. wrong sum)."
      info "Press Enter when ready to run tests."
      read -r

      local counter_exit=0
      run_mvn_tests "$modul" 2>&1 || counter_exit=$?
      if [ "$counter_exit" -eq 0 ]; then
        die "Counter-check failed: tests are still green! At least one test must fail."
      fi
      info "Counter-check passed: tests are red."

      info "Now revert the change. Press Enter when ready."
      read -r

      if ! run_mvn_tests "$modul" 2>&1; then
        die "Tests are not green after revert. Check git diff."
      fi

      local post_diff
      post_diff="$(git diff)"
      if [ "$pre_diff" != "$post_diff" ]; then
        warn "git diff changed compared to pre-counter-check state."
        if ! confirm "Continue anyway?"; then
          die "Aborted."
        fi
      fi
      info "Counter-check complete."
    fi
  else
    step "3/5 Counter-check (skipped for --kurz)"
  fi

  # 4. Run all project tests
  step "4/5 Running all project tests"
  if $DRY_RUN; then
    info "[DRY-RUN] ./mvnw test (or verify)"
  else
    if ! run_mvn_all_tests 2>&1; then
      die "Not all project tests are green."
    fi
    info "All tests green."
  fi

  # 5. Commit
  step "5/5 Commit"
  if $DRY_RUN; then
    info "[DRY-RUN] prompt for commit message and commit"
  else
    local scope="${modul:-app}"
    local has_changes=false
    if ! git diff --quiet 2>/dev/null || ! git diff --cached --quiet 2>/dev/null; then
      has_changes=true
    fi
    if [ "$(git status --porcelain -- "${src_prefix}src/" 2>/dev/null | wc -l | tr -d ' ')" -gt 0 ]; then
      has_changes=true
    fi

    if $has_changes; then
      local default_msg="feat($scope): implement #$nr"
      local commit_msg
      prompt_input "Commit message" commit_msg "$default_msg"

      if [ -f "$run_dir/testaenderung.md" ]; then
        local grund
        grund="$(cat "$run_dir/testaenderung.md")"
        commit_msg="$commit_msg

$grund"
      fi

      git add "${src_prefix}src/" "${src_prefix}pom.xml" pom.xml 2>/dev/null || true
      git commit -m "$commit_msg"
      info "Committed."
    else
      info "No uncommitted changes."
    fi
  fi

  echo "abschluss-ok" >> "$run_dir/status"

  info "Done! Now push and open a pull request, then run:"
  info "  ./agent.sh --status"
}

# ---------------------------------------------------------------------------
# status <issue-nr>
# ---------------------------------------------------------------------------
cmd_status() {
  local nr="$1"
  local run_dir="$RUNS_DIR/issue-$nr"

  if [ ! -f "$run_dir/status" ]; then
    die "No run found for issue #$nr."
  fi

  local owner_repo sha
  owner_repo="$(get_owner_repo)"
  sha="$(git rev-parse HEAD)"

  local status_content
  status_content="$(cat "$run_dir/status")"

  step "Setting commit statuses for $owner_repo@$(printf '%.7s' "$sha")"

  set_status() {
    local context="$1"
    local state="$2"
    local description="$3"

    if $DRY_RUN; then
      info "[DRY-RUN] gh api repos/$owner_repo/statuses/$sha: $context=$state"
      return 0
    fi

    gh api "repos/$owner_repo/statuses/$sha" \
      -f state="$state" \
      -f context="$context" \
      -f description="$description" \
      > /dev/null
  }

  case "$status_content" in
    *check1-ok*)
      set_status "agent/check-1" "success" "Template and assertions reviewed"
      info "agent/check-1: success"
      ;;
  esac

  case "$status_content" in
    *check2-ok*)
      set_status "agent/check-2" "success" "Tests red (assertions fail)"
      info "agent/check-2: success"
      ;;
  esac

  case "$status_content" in
    *abschluss-ok*)
      set_status "agent/abschluss" "success" "All tests green, counter-check passed"
      info "agent/abschluss: success"
      ;;
  esac

  info "Commit statuses set."
}

# ===========================================================================
# MAIN
# ===========================================================================
usage() {
  cat << 'EOF'
Usage: ./agent.sh [options]

Modes:
  (default)                Start pipeline (clarify, plan, template, tests)
  --help                   Interactive AI help
  --help --write           AI help with write access to src/main/
  --commit                 Finalize (tests, counter-check, commit)
  --status                 Set commit statuses (after push)
  init                     Check prerequisites, create files

Options:
  --short                  Short variant (docs/infra, no template/tests)
  --dry-run                Dry run (no AI, no commit, no gh)
EOF
}

# Parse flags
MODE="start"
FLAG_SHORT=false
FLAG_WRITE=false

for arg in "$@"; do
  case "$arg" in
    --dry-run) DRY_RUN=true ;;
    --short)   FLAG_SHORT=true ;;
    --write)   FLAG_WRITE=true ;;
    --help)    MODE="help" ;;
    --commit)  MODE="commit" ;;
    --status)  MODE="status" ;;
    init)      MODE="init" ;;
    *)         err "Unknown option: $arg"; usage; exit 1 ;;
  esac
done

# init needs no issue number
if [ "$MODE" = "init" ]; then
  cmd_init
  exit 0
fi

# Prompt for issue number and extra context
local_nr=""
prompt_input "Issue number" local_nr
if [ -z "$local_nr" ]; then
  die "Issue number is required."
fi

local_extra=""
if [ "$MODE" = "start" ] || [ "$MODE" = "help" ]; then
  prompt_input "Extra prompt (optional, Enter to skip)" local_extra ""
fi

# Route to correct function
case "$MODE" in
  start)  cmd_start "$local_nr" "$local_extra" "$FLAG_SHORT" ;;
  help)   cmd_help "$local_nr" "$local_extra" "$FLAG_WRITE" ;;
  commit) cmd_commit "$local_nr" "$FLAG_SHORT" ;;
  status) cmd_status "$local_nr" ;;
esac
