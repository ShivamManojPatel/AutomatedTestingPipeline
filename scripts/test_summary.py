import os
import sys
import glob
import xml.etree.ElementTree as ET
from pathlib import Path


def test_summary(title, pattern):
    files = glob.glob(pattern, recursive=True)

    print(f"## {title}\n")

    if not files:
        print("No test reports found. Tests may not have executed.\n")
        return

    total = 0
    failed = 0
    skipped = 0
    failures = []

    for file in files:
        root = ET.parse(file).getroot()

        for case in root.iter("testcase"):
            total += 1

            failure = case.find("failure")
            error = case.find("error")

            if failure is not None or error is not None:
                failed += 1
                failures.append(
                    f"{case.get('classname', '')} - "
                    f"{case.get('name', 'Unknown test')}"
                )
            elif case.find("skipped") is not None:
                skipped += 1

    passed = total - failed - skipped

    print("| Metric | Result |")
    print("|---|---:|")
    print(f"| Total | {total} |")
    print(f"| Passed | {passed} |")
    print(f"| Failed | {failed} |")
    print(f"| Skipped | {skipped} |")

    if total:
        print(f"| Pass rate | {passed / total * 100:.2f}% |")

    if failed:
        print("\n**Status: FAILED**\n")
        print("### Failing tests\n")

        for failure in failures:
            print(f"- {failure}")
    elif total and passed:
        print("\n**Status: PASSED**\n")
    else:
        print("\n**Status: No passing tests recorded**\n")


def coverage_summary():
    print("\n## JaCoCo Coverage\n")

    file = Path("target/site/jacoco/jacoco.xml")

    if not file.exists():
        print("Coverage report not found.\n")
        return

    root = ET.parse(file).getroot()

    thresholds = {
        "INSTRUCTION": 55,
        "BRANCH": 60,
        "LINE": 55
    }

    print("| Metric | Actual | Minimum | Status |")
    print("|---|---:|---:|---|")

    for counter in root.findall("counter"):
        metric = counter.get("type")

        if metric not in thresholds:
            continue

        covered = int(counter.get("covered", 0))
        missed = int(counter.get("missed", 0))
        total = covered + missed

        actual = covered / total * 100 if total else 0
        minimum = thresholds[metric]

        status = "PASS" if actual >= minimum else "FAIL"

        print(
            f"| {metric.title()} | {actual:.2f}% | "
            f"{minimum}% | {status} |"
        )


if __name__ == "__main__":
    mode = sys.argv[1]

    summary_file = os.environ.get("GITHUB_STEP_SUMMARY")

    if summary_file:
        sys.stdout = open(
            summary_file, "a", encoding="utf-8"
        )

    if mode == "backend":
        test_summary(
            "Backend Unit Tests",
            "target/surefire-reports/TEST-*.xml"
        )
        coverage_summary()

    elif mode == "frontend":
        test_summary(
            "Frontend Unit Tests",
            "frontend/reports/frontend-results.xml"
        )

    elif mode == "api":
        test_summary(
            "API Test Assertions",
            "reports/api-results.xml"
        )

    elif mode == "selenium":
        test_summary(
            "Selenium UI Tests",
            "target/failsafe-reports/TEST-*.xml"
        )