#!/usr/bin/env bash
# Runs the command it is given and, when that fails because a test JVM crashed in native code
# while no test failed, runs it once more. Any other failure is the command's own, at once.
#
#   bash tools/retry_on_jvm_crash.sh ./gradlew test :app:testDebugUnitTest
#
# For CI (10 Dec 2026). Between 29 Oct and 9 Dec 2026 the debug unit tests died nine times on
# the runners with a SIGSEGV in libc (exit 134): no assertion had failed, and the same commit
# was green on a re-run by hand. Until the cause is known and removed, that re-run is taken
# here, and only that one:
#
#   - a crash is the JVM's own report on disk (hs_err_pid*.log), not a guess from the exit code;
#   - a test that failed is never run again: Gradle writes one result file a class, and a class
#     with a failure in it stops everything. The file named after the run itself («Gradle Test
#     Run :app:…») is where Gradle records the dead JVM, and does not count as a test;
#   - once. A second crash fails the run.
#
# A crash retried is not a crash hidden: the run carries a warning, the summary says which
# report to read, and the workflow uploads the reports whatever the outcome.

set -u

"$@" && exit 0
status=$?

crashes=$(find . -name 'hs_err_pid*.log' -not -path './.git/*')
if [ -z "$crashes" ]; then
    exit "$status"
fi

failed=$(find . -path '*/build/test-results/*' -name 'TEST-*.xml' ! -name 'TEST-Gradle#20Test#20Run*' \
    -exec grep -lE '<testsuite [^>]*(failures|errors)="[1-9]' {} +)
if [ -n "$failed" ]; then
    echo "A test JVM crashed, and tests failed too: not run again."
    echo "$failed"
    exit "$status"
fi

echo "::warning title=A test JVM crashed in native code::No test had failed: the command is run once more. The JVM's reports are in the run's «jvm-crash-reports» artifact."
if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
    {
        echo "### A test JVM crashed in native code"
        echo
        echo "No test had failed, so the command was run once more. The JVM's own reports, in the «jvm-crash-reports» artifact:"
        echo
        echo "$crashes" | sed 's/^/- `/; s/$/`/'
    } >> "$GITHUB_STEP_SUMMARY"
fi

"$@"
