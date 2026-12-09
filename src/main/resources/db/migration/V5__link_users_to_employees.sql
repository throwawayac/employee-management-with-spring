-- optional: the employee behind an account. NULL for accounts that aren't employees, like admin;
-- UNIQUE: an employee has at most one account
ALTER TABLE users ADD COLUMN employee_id BIGINT UNIQUE REFERENCES employees (employee_id);
