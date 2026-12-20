export function getRoleHome(role?: string): string {
  switch (role) {
    case 'EMPLOYER':
      return '/employer/dashboard'

    case 'ADMIN':
      return '/admin/vacancies'

    default:
      return '/dashboard'
  }
}