/** One page of a longer list, as Spring Boot's Page<T> sends it. */
export interface Page<T> {
  content: T[];
  number: number; // the current page, starting at 0
  totalPages: number;
  totalElements: number;
}
