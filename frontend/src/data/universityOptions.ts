export interface FacultyOption {
  name: string
  departments: string[]
}

export const FACULTIES: FacultyOption[] = [
  {
    name: 'Faculty of Computing & Technology',
    departments: [
      'Department of Software Engineering',
      'Department of Computer Systems Engineering',
      'Department of Applied Computing',
    ],
  },
  {
    name: 'Faculty of Science',
    departments: [
      'Department of Statistics & Computer Science',
      'Department of Mathematics',
      'Department of Physics & Electronics',
      'Department of Chemistry',
      'Department of Industrial Management',
    ],
  },
  {
    name: 'Faculty of Commerce & Management Studies',
    departments: [
      'Department of Accountancy',
      'Department of Commerce & Financial Management',
      'Department of Finance',
      'Department of Human Resource Management',
      'Department of Marketing Management',
    ],
  },
  {
    name: 'Faculty of Humanities',
    departments: [
      'Department of English',
      'Department of Linguistics',
      'Department of Modern Languages',
      'Department of Fine Arts',
    ],
  },
  {
    name: 'Faculty of Social Sciences',
    departments: [
      'Department of Economics',
      'Department of Mass Communication',
      'Department of Library & Information Science',
      'Department of Sociology',
    ],
  },
  {
    name: 'Faculty of Medicine',
    departments: [
      'Department of Medicine',
      'Department of Public Health',
      'Department of Disability Studies',
    ],
  },
]

export const BATCHES: string[] = [
  '2020/2021',
  '2021/2022',
  '2022/2023',
  '2023/2024',
  '2024/2025',
]

export const GRADUATION_YEARS: string[] = Array.from({ length: 16 }, (_, index) =>
  String(2025 - index),
)

export const DEGREES: string[] = [
  'BSc in Software Engineering',
  'BSc in Computer Science',
  'BSc in Information Technology',
  'BSc in Physical Science',
  'BSc in Biological Science',
  'BCom (Special)',
  'BBA in Management',
  'BA (Honours)',
  'MBBS',
]

export function getDepartmentsForFaculty(facultyName: string): string[] {
  const match = FACULTIES.find((faculty) => faculty.name === facultyName)
  if (match) {
    return match.departments
  }
  return FACULTIES.flatMap((faculty) => faculty.departments)
}
