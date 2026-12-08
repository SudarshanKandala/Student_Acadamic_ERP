#!/usr/bin/env python3
"""Local API smoke tests for Academic ERP use case 3.3 (standard library only)."""

import json
import sys
import urllib.error
import urllib.request

BASE = "http://localhost:8080"


def request(method, path, token=None, body=None):
    headers = {"Accept": "application/json"}
    data = None
    if body is not None:
        headers["Content-Type"] = "application/json"
        data = json.dumps(body).encode("utf-8")
    if token:
        headers["Authorization"] = f"Bearer {token}"
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=8) as response:
            raw = response.read().decode("utf-8")
            return response.status, json.loads(raw) if raw else None
    except urllib.error.HTTPError as error:
        raw = error.read().decode("utf-8")
        try:
            payload = json.loads(raw) if raw else None
        except json.JSONDecodeError:
            payload = {"raw": raw}
        return error.code, payload
    except urllib.error.URLError as error:
        raise RuntimeError(f"Cannot connect to {BASE}. Start Spring Boot first. Details: {error}") from error


def check(condition, message):
    if not condition:
        raise AssertionError(message)
    print(f"  PASS  {message}")


def main():
    print("Academic ERP 3.3 API smoke tests")
    print("--------------------------------")

    status, _ = request("POST", "/api/auth/login", body={})
    check(status == 400, "empty login request is rejected by backend validation")
    status, _ = request("POST", "/api/auth/login", body={
        "employeeId": "FAC1001",
        "password": "wrong-password",
    })
    check(status == 401, "invalid password is rejected")

    status, response = request("POST", "/api/auth/login", body={
        "employeeId": "FAC1001",
        "password": "Faculty@123",
    })
    check(status == 200 and response.get("accessToken"), "faculty login returns an access token")
    check(response.get("account", {}).get("role") == "NORMAL_USER", "faculty account receives the required NORMAL_USER role")
    token = response["accessToken"]

    status, _ = request("GET", "/api/faculty/courses")
    check(status == 401, "protected endpoint rejects a request without a token")

    status, _ = request("GET", "/api/admin/summary", token)
    check(status == 403, "faculty role cannot access Admin-only summary endpoint")

    status, _ = request("POST", "/api/auth/oauth/exchange", body={})
    check(status == 400, "empty OAuth code exchange request is rejected by validation")

    status, courses = request("GET", "/api/faculty/courses", token)
    check(status == 200 and len(courses) >= 3, "faculty can view assigned courses")
    c303 = next((course for course in courses if course["courseCode"] == "CSE303"), None)
    c301 = next((course for course in courses if course["courseCode"] == "CSE301"), None)
    check(c303 is not None and c301 is not None, "demo data includes CSE301 and CSE303 for FAC1001")

    status, students = request("GET", f"/api/faculty/courses/{c303['id']}/students", token)
    check(status == 200 and len(students) == 6, "course roster includes enrolled students only")
    student_ids = [student["studentId"] for student in students]
    check(len(student_ids) >= 3, "enough enrolled students exist for grading checks")

    # Validation: marks outside the allowed range and empty request body.
    target = student_ids[0]
    status, _ = request("PUT", f"/api/faculty/courses/{c303['id']}/students/{target}/grade", token, {"marks": -1})
    check(status == 400, "negative marks are rejected")
    status, _ = request("PUT", f"/api/faculty/courses/{c303['id']}/students/{target}/grade", token, {"marks": 100.01})
    check(status == 400, "marks above 100 are rejected")
    status, _ = request("PUT", f"/api/faculty/courses/{c303['id']}/students/{target}/grade", token, {"marks": 12.345})
    check(status == 400, "more than two decimal places are rejected")
    status, _ = request("PUT", f"/api/faculty/courses/{c303['id']}/students/{target}/grade", token, {})
    check(status == 400, "missing marks are rejected")

    status, saved = request("PUT", f"/api/faculty/courses/{c303['id']}/students/{target}/grade", token, {"marks": 0})
    check(status == 200 and saved["updatedCount"] == 1, "zero is accepted as a valid mark")
    status, saved = request("PUT", f"/api/faculty/courses/{c303['id']}/students/{target}/grade", token, {"marks": 100})
    check(status == 200 and saved["grades"][0]["marks"] == 100, "100 is accepted and an existing grade is updated")

    status, _ = request("PUT", f"/api/faculty/courses/{c303['id']}/grades/bulk", token, {"grades": []})
    check(status == 400, "empty group grading request is rejected")

    # Duplicate student IDs are rejected before writing.
    status, _ = request("PUT", f"/api/faculty/courses/{c303['id']}/grades/bulk", token, {
        "grades": [
            {"studentId": student_ids[1], "marks": 55},
            {"studentId": student_ids[1], "marks": 75},
        ]
    })
    check(status == 400, "duplicate student IDs in a group are rejected")

    # The H2 database persists across test runs and the UI, so this student may
    # already have a grade. Snapshot the current mark instead of assuming None.
    # The attempted value is guaranteed to differ from the snapshot if a grade exists.
    ungraded_id = student_ids[1]
    status, before_roster = request("GET", f"/api/faculty/courses/{c303['id']}/students", token)
    check(status == 200, "course roster can be read before the rollback check")
    before_entry = next(student for student in before_roster if student["studentId"] == ungraded_id)
    before_mark = before_entry["marks"]
    attempted_mark = 62 if before_mark is None else (0 if float(before_mark) != 0 else 100)

    non_existent_student_id = 999999999
    status, _ = request("PUT", f"/api/faculty/courses/{c303['id']}/grades/bulk", token, {
        "grades": [
            {"studentId": ungraded_id, "marks": attempted_mark},
            {"studentId": non_existent_student_id, "marks": 82},
        ]
    })
    check(status == 404, "group request containing a non-existent student is rejected")
    status, updated_roster = request("GET", f"/api/faculty/courses/{c303['id']}/students", token)
    first_entry = next(student for student in updated_roster if student["studentId"] == ungraded_id)
    same_mark = (before_mark is None and first_entry["marks"] is None) or (
        before_mark is not None and first_entry["marks"] is not None
        and round(float(before_mark), 2) == round(float(first_entry["marks"]), 2)
    )
    check(same_mark, "failed group request leaves all pre-existing marks unchanged (no partial save)")

    # Verify the distinction between a non-existent student (404) and an existing
    # student who is not enrolled in this course (409). Discover candidates from
    # another course taught by this faculty member rather than relying on DB IDs.
    status, full_roster = request("GET", f"/api/faculty/courses/{c301['id']}/students", token)
    all_students = {student["studentId"] for student in full_roster}
    c303_students = set(student_ids)
    not_enrolled_ids = sorted(all_students - c303_students)
    if not_enrolled_ids:
        non_enrolled_id = not_enrolled_ids[0]
        status, _ = request("PUT", f"/api/faculty/courses/{c303['id']}/students/{non_enrolled_id}/grade", token, {"marks": 50})
        check(status == 409, "an existing student not enrolled in the selected course cannot be graded")

        # The same invalid enrollment in a group must also reject the entire batch.
        status, before_roster = request("GET", f"/api/faculty/courses/{c303['id']}/students", token)
        rollback_student_id = student_ids[2]
        before_entry = next(student for student in before_roster if student["studentId"] == rollback_student_id)
        before_mark = before_entry["marks"]
        attempted_mark = 63 if before_mark is None else (0 if float(before_mark) != 0 else 100)
        status, _ = request("PUT", f"/api/faculty/courses/{c303['id']}/grades/bulk", token, {
            "grades": [
                {"studentId": rollback_student_id, "marks": attempted_mark},
                {"studentId": non_enrolled_id, "marks": 50},
            ]
        })
        check(status == 409, "group request containing an enrolled-course mismatch is rejected")
        status, after_roster = request("GET", f"/api/faculty/courses/{c303['id']}/students", token)
        after_entry = next(student for student in after_roster if student["studentId"] == rollback_student_id)
        same_mark = (before_mark is None and after_entry["marks"] is None) or (
            before_mark is not None and after_entry["marks"] is not None
            and round(float(before_mark), 2) == round(float(after_entry["marks"]), 2)
        )
        check(same_mark, "non-enrolled group request leaves earlier entries unchanged")
    else:
        print("  SKIP  existing-but-not-enrolled sample check (no candidate found in CSE301 roster)")

    # Valid group update with different marks for each student.
    group_ids = student_ids[2:4]
    status, bulk_response = request("PUT", f"/api/faculty/courses/{c303['id']}/grades/bulk", token, {
        "grades": [
            {"studentId": group_ids[0], "marks": 71.25},
            {"studentId": group_ids[1], "marks": 84},
        ]
    })
    check(status == 200 and bulk_response["updatedCount"] == 2, "group grading saves different marks atomically")

    # FAC1002 must not access a course assigned only to FAC1001.
    status, second_login = request("POST", "/api/auth/login", body={
        "employeeId": "FAC1002",
        "password": "Faculty@123",
    })
    check(status == 200, "second faculty demo account can log in")
    status, _ = request("GET", f"/api/faculty/courses/{c301['id']}/students", second_login["accessToken"])
    check(status == 404, "faculty cannot open a course assigned only to another faculty member")

    request("POST", "/api/auth/logout", token)
    status, _ = request("GET", "/api/faculty/courses", token)
    check(status == 401, "logged-out token is revoked")

    print("\nAll smoke tests passed.")
    print("Note: the script writes sample grade records to backend/data/academic_erp.mv.db.")


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"\nSMOKE TEST FAILED: {exc}", file=sys.stderr)
        sys.exit(1)
