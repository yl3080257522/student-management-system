export function exportStudentScoresCsv(student, scores = []) {
  const avg = student?.avgScore ?? calcAvg(scores)
  const total = student?.totalScore ?? calcTotal(scores)
  const lines = [
    ['学号', '姓名', '学院', '班级', '课程代码', '课程名称', '学期', '成绩', '总分', '平均分'],
    ...scores.map(s => [
      student.studentNo || '',
      student.name || '',
      student.collegeName || '',
      student.className || '',
      s.courseCode || '',
      s.courseName || '',
      s.examTerm || '',
      s.score ?? '',
      total ?? '',
      avg ?? ''
    ])
  ]
  if (!scores.length) {
    lines.push([
      student.studentNo || '',
      student.name || '',
      student.collegeName || '',
      student.className || '',
      '', '', '', '',
      total ?? '',
      avg ?? ''
    ])
  }
  downloadCsv(lines, `成绩单_${student.studentNo || student.name || 'student'}.csv`)
}

/** 导出某一学年全体学生成绩（含两学期），并附带每人总分/平均分 */
export function exportAcademicYearScoresCsv(academicYear, scoreRows = []) {
  const byStudent = new Map()
  for (const row of scoreRows) {
    const key = row.studentId || row.studentNo
    if (!byStudent.has(key)) {
      byStudent.set(key, {
        studentNo: row.studentNo,
        studentName: row.studentName,
        collegeName: row.collegeName,
        className: row.className,
        scores: []
      })
    }
    byStudent.get(key).scores.push(row)
  }

  const lines = [
    ['学年', '学号', '姓名', '学院', '班级', '课程代码', '课程名称', '学期', '成绩', '学年总分', '学年平均分']
  ]
  for (const stu of byStudent.values()) {
    const total = calcTotal(stu.scores)
    const avg = calcAvg(stu.scores)
    if (!stu.scores.length) {
      lines.push([academicYear, stu.studentNo, stu.studentName, stu.collegeName, stu.className, '', '', '', '', total, avg])
      continue
    }
    for (const s of stu.scores) {
      lines.push([
        academicYear,
        stu.studentNo || '',
        stu.studentName || '',
        stu.collegeName || '',
        stu.className || '',
        s.courseCode || '',
        s.courseName || '',
        s.examTerm || '',
        s.score ?? '',
        total,
        avg
      ])
    }
  }
  downloadCsv(lines, `学年成绩_${academicYear}.csv`)
}

function downloadCsv(lines, filename) {
  const csv = '\uFEFF' + lines.map(row => row.map(escapeCsv).join(',')).join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  URL.revokeObjectURL(url)
}

function calcAvg(scores) {
  if (!scores.length) return ''
  const sum = scores.reduce((acc, s) => acc + Number(s.score || 0), 0)
  return Math.round((sum / scores.length) * 100) / 100
}

function calcTotal(scores) {
  if (!scores.length) return ''
  return Math.round(scores.reduce((acc, s) => acc + Number(s.score || 0), 0) * 100) / 100
}

function escapeCsv(value) {
  const text = String(value ?? '')
  if (/[",\n]/.test(text)) {
    return `"${text.replace(/"/g, '""')}"`
  }
  return text
}
