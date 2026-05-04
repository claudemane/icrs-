from __future__ import annotations

import json
import re
from dataclasses import dataclass
from hashlib import md5
from pathlib import Path
from typing import Iterable

from openpyxl import load_workbook


SOURCE_DIR = Path(r"C:\Users\User\Downloads\Telegram Desktop")
OUTPUT_FILE = Path(
    r"C:\Users\User\OneDrive\Documents\ICRS_project\ICRS\data\src\main\java\com\example\icrs\data\local\GeneratedCourseSeed.kt"
)


SEMESTER_RE = re.compile(r"(\d+)\s*семестр", re.IGNORECASE)
YEAR_RE = re.compile(r"(20\d{2}-20\d{2})")
SPECIALTY_RE = re.compile(r"([67][BВ]\d{5})\s*-?\s*([^\"»]+)")


@dataclass(frozen=True)
class ParsedCourse:
    specialty: str
    academic_year: str
    course_code: str
    title: str
    component: str
    category: str
    semester: int
    credits: int
    contact_hours: int
    academic_formula: str
    control_form: str
    prerequisites: str


def kotlin_escape(value: str) -> str:
    escaped: list[str] = []
    for ch in value:
        code = ord(ch)
        if ch == "\\":
            escaped.append("\\\\")
        elif ch == "\"":
            escaped.append("\\\"")
        elif ch == "\n":
            escaped.append("\\n")
        elif 32 <= code <= 126:
            escaped.append(ch)
        else:
            escaped.append(f"\\u{code:04x}")
    return "".join(escaped)


def normalize_text(value: object) -> str:
    if value is None:
        return ""
    text = str(value).replace("\n", " ").strip()
    return re.sub(r"\s+", " ", text)


def first_year(texts: Iterable[str], fallback: str) -> str:
    for text in texts:
        match = YEAR_RE.search(text)
        if match:
            return match.group(1)
    match = YEAR_RE.search(fallback)
    return match.group(1) if match else "unknown"


def first_specialty(texts: Iterable[str], fallback: str) -> str:
    for text in texts:
        match = SPECIALTY_RE.search(text.replace("«", "").replace("»", ""))
        if match:
            code = match.group(1).replace("В", "B")
            name = match.group(2).strip(" -")
            return f"{code} - {name}"
    fallback_match = SPECIALTY_RE.search(fallback)
    if fallback_match:
        code = fallback_match.group(1).replace("В", "B")
        name = fallback_match.group(2).replace("_", " ").strip(" -")
        return f"{code} - {name}"
    return fallback


def is_rup_workbook(path: Path) -> bool:
    workbook = load_workbook(path, data_only=True)
    try:
        for sheet in workbook.worksheets:
            for row in sheet.iter_rows(min_row=1, max_row=25, values_only=True):
                joined = " ".join(normalize_text(cell) for cell in row if cell is not None)
                if "Рабочий учебный план" in joined:
                    return True
    finally:
        workbook.close()
    return False


def find_header_row(sheet) -> int | None:
    for row_idx in range(1, min(sheet.max_row, 60) + 1):
        values = [normalize_text(sheet.cell(row_idx, col).value).lower() for col in range(1, sheet.max_column + 1)]
        has_title = any("наименование дисциплины" in value for value in values)
        has_code = any(value == "код" or "код дисциплины" in value for value in values)
        if has_title and has_code:
            return row_idx
    return None


def find_matching_sheet(workbook):
    for sheet in workbook.worksheets:
        if find_header_row(sheet) is not None:
            return sheet
    return workbook.worksheets[0]


def find_col(headers: list[str], start: int, end: int, *needles: str) -> int:
    for idx in range(start, end + 1):
        value = headers[idx - 1]
        if any(needle in value for needle in needles):
            return idx
    return -1


def compute_difficulty(credits: int, control_form: str) -> str:
    if credits >= 6:
        return "Hard"
    if credits == 5 or "экзам" in control_form.lower():
        return "Medium"
    return "Easy"


def compute_failure_rate(key: str) -> float:
    value = int(md5(key.encode("utf-8")).hexdigest()[:8], 16)
    return 12.0 + float(value % 37)


def compute_review(title: str, semester: int, category: str) -> str:
    templates = [
        "Students usually call this course useful and manageable if they stay consistent during the semester.",
        "Feedback is mostly positive: the subject is interesting, but regular practice matters a lot.",
        "Many students say the workload is fair, though the course becomes harder closer to final assessment.",
        "This course is often described as important for the program because it builds a strong foundation.",
    ]
    value = int(md5(f"{title}|{semester}|{category}".encode("utf-8")).hexdigest()[:4], 16)
    return templates[value % len(templates)]


def compute_description(course: ParsedCourse) -> str:
    parts = [
        f"Semester {course.semester}",
        f"{course.credits} credits",
    ]
    if course.contact_hours > 0:
        parts.append(f"{course.contact_hours} contact hours per week")
    if course.control_form:
        parts.append(f"Control: {course.control_form}")
    if course.academic_formula:
        parts.append(f"Formula: {course.academic_formula}")
    return ". ".join(parts) + "."


def parse_sheet(path: Path) -> list[ParsedCourse]:
    workbook = load_workbook(path, data_only=True)
    try:
        sheet = find_matching_sheet(workbook)
        header_row = find_header_row(sheet)
        if header_row is None:
            return []

        top_texts = []
        for row_idx in range(1, min(header_row, 25) + 1):
            row_values = [normalize_text(sheet.cell(row_idx, col).value) for col in range(1, min(sheet.max_column, 24) + 1)]
            joined = " ".join(value for value in row_values if value)
            if joined:
                top_texts.append(joined)

        specialty = first_specialty(top_texts, path.stem)
        academic_year = first_year(top_texts, path.stem)

        headers = [normalize_text(sheet.cell(header_row, col).value).lower() for col in range(1, sheet.max_column + 1)]
        code_cols = [idx for idx, value in enumerate(headers, start=1) if value == "код" or "код дисциплины" in value]
        if len(code_cols) < 2:
            return []

        blocks = []
        block_starts = [1, code_cols[1], sheet.max_column + 1]
        for block_index in range(2):
            start = block_starts[block_index]
            end = block_starts[block_index + 1] - 1
            code_col = code_cols[block_index]
            title_col = find_col(headers, code_col, end, "наименование дисциплины")
            if title_col == -1:
                continue
            blocks.append(
                {
                    "component_col": find_col(headers, start, code_col - 1, "компонент"),
                    "code_col": code_col,
                    "title_col": title_col,
                    "category_col": find_col(headers, title_col, end, "цикл"),
                    "credits_col": find_col(headers, title_col, end, "объем"),
                    "contact_col": find_col(headers, title_col, end, "контакт"),
                    "formula_col": find_col(headers, title_col, end, "формула", "лек/лаб/сем"),
                    "control_col": find_col(headers, title_col, end, "форма контроля"),
                    "prereq_col": find_col(headers, title_col, end, "пререквиз"),
                    "semester": None,
                }
            )

        parsed: list[ParsedCourse] = []
        for row_idx in range(header_row + 1, sheet.max_row + 1):
            for block in blocks:
                code_value = normalize_text(sheet.cell(row_idx, block["code_col"]).value)
                title_value = normalize_text(sheet.cell(row_idx, block["title_col"]).value)

                sem_match = SEMESTER_RE.search(code_value)
                if sem_match:
                    block["semester"] = int(sem_match.group(1))
                    continue

                if not code_value or not title_value:
                    continue
                if code_value.lower() in {"всего", "итого"} or title_value.lower() in {"всего", "итого"}:
                    continue
                if block["semester"] is None:
                    continue

                component = normalize_text(sheet.cell(row_idx, block["component_col"]).value) if block["component_col"] != -1 else ""
                category = normalize_text(sheet.cell(row_idx, block["category_col"]).value) if block["category_col"] != -1 else ""
                credits_raw = normalize_text(sheet.cell(row_idx, block["credits_col"]).value) if block["credits_col"] != -1 else ""
                contact_raw = normalize_text(sheet.cell(row_idx, block["contact_col"]).value) if block["contact_col"] != -1 else ""
                formula = normalize_text(sheet.cell(row_idx, block["formula_col"]).value) if block["formula_col"] != -1 else ""
                control_form = normalize_text(sheet.cell(row_idx, block["control_col"]).value) if block["control_col"] != -1 else ""
                prerequisites = normalize_text(sheet.cell(row_idx, block["prereq_col"]).value) if block["prereq_col"] != -1 else ""

                parsed.append(
                    ParsedCourse(
                        specialty=specialty,
                        academic_year=academic_year,
                        course_code=code_value,
                        title=title_value,
                        component=component,
                        category=category,
                        semester=block["semester"],
                        credits=int(float(credits_raw)) if credits_raw else 0,
                        contact_hours=int(float(contact_raw)) if contact_raw and re.fullmatch(r"\d+(\.\d+)?", contact_raw) else 0,
                        academic_formula=formula,
                        control_form=control_form,
                        prerequisites=prerequisites,
                    )
                )
        return parsed
    finally:
        workbook.close()


def main() -> None:
    source_files = sorted([path for path in SOURCE_DIR.iterdir() if path.suffix.lower() == ".xlsx"])
    parsed_courses: list[ParsedCourse] = []

    for path in source_files:
        try:
            if is_rup_workbook(path):
                parsed_courses.extend(parse_sheet(path))
        except Exception as exc:
            print(f"Skipped {path.name}: {exc}")

    unique: dict[tuple[str, str, str, int, str], ParsedCourse] = {}
    for course in parsed_courses:
        key = (
            course.specialty,
            course.academic_year,
            course.course_code,
            course.semester,
            course.title,
        )
        unique[key] = course

    ordered_courses = sorted(
        unique.values(),
        key=lambda item: (item.specialty, item.academic_year, item.semester, item.course_code, item.title),
    )

    OUTPUT_FILE.parent.mkdir(parents=True, exist_ok=True)
    lines = [
        "package com.example.icrs.data.local",
        "",
        "object GeneratedCourseSeed {",
        "    val courses = listOf(",
    ]

    for index, course in enumerate(ordered_courses, start=1):
        difficulty = compute_difficulty(course.credits, course.control_form)
        failure_rate = compute_failure_rate(
            f"{course.specialty}|{course.academic_year}|{course.course_code}|{course.semester}|{course.title}"
        )
        description = compute_description(course)
        review = compute_review(course.title, course.semester, course.category)
        lines.extend(
            [
                "        CourseEntity(",
                f"            id = {index},",
                f"            specialty = \"{kotlin_escape(course.specialty)}\",",
                f"            academicYear = \"{kotlin_escape(course.academic_year)}\",",
                f"            courseCode = \"{kotlin_escape(course.course_code)}\",",
                f"            title = \"{kotlin_escape(course.title)}\",",
                f"            component = \"{kotlin_escape(course.component)}\",",
                f"            category = \"{kotlin_escape(course.category)}\",",
                f"            semester = {course.semester},",
                f"            credits = {course.credits},",
                f"            contactHours = {course.contact_hours},",
                f"            academicFormula = \"{kotlin_escape(course.academic_formula)}\",",
                f"            controlForm = \"{kotlin_escape(course.control_form)}\",",
                f"            prerequisites = \"{kotlin_escape(course.prerequisites)}\",",
                f"            difficulty = \"{difficulty}\",",
                f"            failureRate = {failure_rate:.1f},",
                f"            description = \"{kotlin_escape(description)}\",",
                f"            review = \"{kotlin_escape(review)}\"",
                "        ),",
            ]
        )

    lines.extend(
        [
            "    )",
            "}",
            "",
        ]
    )

    OUTPUT_FILE.write_text("\n".join(lines), encoding="utf-8")
    print(json.dumps({"courses": len(ordered_courses), "output": str(OUTPUT_FILE)}, ensure_ascii=False))


if __name__ == "__main__":
    main()
