#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

jar_path="${1:-target/NetworkStorage-1.5.0.jar}"
if [[ ! -f "${jar_path}" ]]; then
  echo "Missing shaded jar: ${jar_path}" >&2
  exit 1
fi

smoke_dir="$(mktemp -d)"
trap 'rm -rf "$smoke_dir"' EXIT
cat > "$smoke_dir/SqliteSmoke.java" <<'JAVA'
import java.sql.*;
class SqliteSmoke {
    public static void main(String[] args) throws Exception {
        Class.forName("org.sqlite.JDBC");
        try (var connection = DriverManager.getConnection("jdbc:sqlite::memory:");
             var statement = connection.createStatement();
             var result = statement.executeQuery("select sqlite_version()")) {
            if (!result.next()) throw new IllegalStateException("SQLite returned no version");
            System.out.println("shaded sqlite=" + result.getString(1));
        }
    }
}
JAVA
java --class-path "$jar_path" "$smoke_dir/SqliteSmoke.java"
