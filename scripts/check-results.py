"""Require one successful Gradle instrumentation result per planned scenario."""

from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET


expected = [f"s{i:02}" for i in range(1, 13)]
actual = []
for report in sorted(Path(sys.argv[1]).rglob("TEST-*.xml")):
    suite = ET.parse(report).getroot()
    cases = suite.findall("testcase")
    if suite.tag != "testsuite" or not cases or int(suite.get("tests", "-1")) != len(cases):
        sys.exit(f"Invalid test count or suite in {report}")
    for counter, tag in (("failures", "failure"), ("errors", "error"),
                         ("skipped", "skipped"), ("disabled", "disabled")):
        if int(suite.get(counter, "0")) or suite.find(f".//{tag}") is not None:
            sys.exit(f"Unsuccessful suite ({counter}) in {report}")
    for case in cases:
        name = case.get("name", "")
        match = re.fullmatch(r"(s\d{2})_\w+", name)
        if not match:
            sys.exit(f"Unexpected test in {report}: {name}")
        actual.append(match[1])

if sorted(actual) != expected:
    sys.exit(f"Expected S01–S12 exactly once, found {sorted(actual)}")
print("Passed 12/12: S01–S12")
