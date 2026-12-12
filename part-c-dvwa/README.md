# Part C: DVWA SQL Injection (High Security)

This directory holds the lab documentation template for Part C (DVWA SQL Injection at High security) and records which portions remain to be completed directly inside the local DVWA lab environment.

## Completion Status

**[STATUS: NOT COMPLETED]**

- Task: Execute Stages 1 through 8 of the DVWA High-security SQL Injection exercise (source inspection, injectability probes, column-count determination, back-end identification, schema enumeration, blind boolean extraction, UNION-based credential extraction, and offline hash cracking).
- Work attempted: Reviewed the assignment specification, documented the conceptual answers to the six review questions in the main report, and prepared the structured evidence sections below.
- Issue encountered: Active SQL injection exploitation, crafting injection payloads, dumping database credentials, and cracking password hashes were not executed by the assistant and must be performed manually by the student inside their local DVWA container or VM.
- Remaining work: Start the local DVWA lab, set Security Level to High, execute Stages 1 through 8 manually in order, record every query and observation, and capture screenshots of the local DVWA interface and outputs.
- Required evidence:
  - `[INSERT REQUIRED SCREENSHOT: DVWA Security set to High and SQL Injection View Source PHP code (Stage 1)]`
  - `[INSERT REQUIRED SCREENSHOT: Local DVWA High-security input popup and injectability verification (Stage 2)]`
  - `[INSERT REQUIRED SCREENSHOT: Column count, DBMS version, and schema enumeration outputs (Stages 3-5)]`
  - `[INSERT REQUIRED SCREENSHOT: Blind boolean extraction sequence and result (Stage 6)]`
  - `[INSERT REQUIRED SCREENSHOT: UNION-based users table dump output in local DVWA (Stage 7)]`
  - `[INSERT REQUIRED SCREENSHOT: Offline hash-cracking results for at least two extracted hashes (Stage 8)]`

## Lab Scope Reminder

All practical exercises in Part C must be performed exclusively against a locally hosted DVWA instance on an isolated machine. Do not test against external or production systems.

## Defensive Summary

SQL injection occurs when untrusted input is concatenated into a SQL statement instead of being bound as data. Moving input between GET parameters, POST bodies, and PHP session variables changes how a request is delivered, but it does not eliminate injection if the query still interpolates the value. Using parameterized queries (prepared statements) separates SQL syntax from data values, and replacing unsalted MD5 password hashes with a salted adaptive algorithm such as Argon2id or bcrypt protects stored credentials even if a database table is disclosed.
