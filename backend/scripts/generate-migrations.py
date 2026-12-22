#!/usr/bin/env python3
"""Generate and verify the pinned Classic Store Flyway migrations.

The source is read from the exact immutable Git commit below. No branch tip or
working-tree copy is accepted as the source of truth.
"""
from __future__ import annotations

import argparse
import difflib
import hashlib
import re
import subprocess
import sys
from pathlib import Path

SOURCE_REPO = "mosalah00x-source/classic-store-New"
SOURCE_COMMIT = "0c6e9f1ad9614aba87e2a91b5e7f5f3c72b4ee85"
SOURCE_PATH = "db/reference/Classic_Store_Consolidated_V1-V7.sql"
EXPECTED_SOURCE_SHA256 = "a5c265bf2cda1c457dbe989994ef4314d3ff932472e65dbf190934dea0664ff8"
V8_SOURCE_COMMIT = "ba3169f71dcf72924b3772221f2c4bcb18d1d76c"
V8_SOURCE_PATH = "backend/db/reference/Classic_Store_V8.sql"
EXPECTED_V8_SOURCE_SHA256 = "2ec6fe1a86a9b997b6828af3df0fee2200c1c5f318a1c93a922980eb64057d51"
V9_SOURCE_COMMIT = "24be4b52bb5888e705f39e45d271c2377890a39f"
V9_SOURCE_PATH = "backend/db/reference/Classic_Store_V9.sql"
EXPECTED_V9_SOURCE_SHA256 = "6af7882593da3e41d533842423fd9028a05f9b68902326674f2c926fed01dcc0"
V10_SOURCE_COMMIT = "02813dae9dd068447c8e397e1b1ddd172ae570a1"
V10_SOURCE_PATH = "backend/db/reference/Classic_Store_V10.sql"
EXPECTED_V10_SOURCE_SHA256 = "691cae5605b06b5ff355241a80df920ecc21f7564e076acdab68b83c7e5f6224"
ROOT = Path(__file__).resolve().parents[2]
MIGRATION_DIR = ROOT / "backend/src/main/resources/db/migration"
LOCK_PATH = ROOT / "backend/db-source.lock"
LEGACY_NAMES = [
    "V1__baseline_types_identity.sql",
    "V2__catalog.sql",
    "V3__inventory.sql",
    "V4__cart_orders_reservations.sql",
    "V5__payments_shipping_returns_outbox.sql",
    "V6__functions_allocation.sql",
    "V7__integrity_and_reservation_hardening.sql",
]
V8_NAME = "V8__add_editor_role.sql"
V9_NAME = "V9__permissions_and_audit_schema.sql"
V10_NAME = "V10__admin_first_login_password_state.sql"
NAMES = [*LEGACY_NAMES, V8_NAME, V9_NAME, V10_NAME]
EXPECTED_V8_MIGRATION_HASH = "b3cd24e17478419bc86285503217094feacc12cb91b91fcdc1b20a80d7673b89"
EXPECTED_V10_MIGRATION_HASH = "8821556d515278f5a195800a85a5f45bb74fea80bac04577d2bdb14013a66b41"
EXPECTED_LEGACY_HASHES = {
    "V1__baseline_types_identity.sql": "8dcde370f5fa7801549755865985e930434100834054bf81fba3cfb060450575",
    "V2__catalog.sql": "08ff2e99ee95e2acd4e581c0cbc1d36507854a72862b54500085ceba7a4f10e8",
    "V3__inventory.sql": "85610db6958286210fd354dadbe1f0a896cd0c07c6c035364688b25a2f70bca1",
    "V4__cart_orders_reservations.sql": "973f4c36bb561dc5b38f2f6efb7179bf05359ea648a20de2f8fca985c27ce331",
    "V5__payments_shipping_returns_outbox.sql": "127aa6dec788c2b987784c70df7f79a514d68173f071dd3fc81be886a8b1823e",
    "V6__functions_allocation.sql": "102ff0bb7d704dc49b659f706b09b4bd09b5ce589962d20295e0c9ec79f57433",
    "V7__integrity_and_reservation_hardening.sql": "ac5fd8eb0dd11f5f4893af3bb35a0ea49af770f3ebb956ef53d3132c737e1be8",
}
BLOCK_RE = re.compile(r"(?:^|\n)BEGIN;\s*(.*?)\s*COMMIT;", re.DOTALL)
V7_NOTE_RE = re.compile(
    r"/\* -------------------------------------------------------------------------\n"
    r"   V7 RESULTING CONTRACT[\s\S]*?------------------------------------------------------------------------- \*/"
)

def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()

def load_pinned_source(commit: str = SOURCE_COMMIT, path: str = SOURCE_PATH) -> bytes:
    spec = f"{commit}:{path}"
    result = subprocess.run(
        ["git", "show", spec],
        cwd=ROOT,
        check=True,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
    )
    return result.stdout

def classify_comments(source: str, blocks: list[str]) -> list[list[str]]:
    tables: dict[str, int] = {}
    functions: dict[str, int] = {}
    types: dict[str, int] = {}
    for version, block in enumerate(blocks, start=1):
        for name in re.findall(r"CREATE\s+TABLE\s+store\.([a-z_]+)", block, re.I):
            tables[name] = version
        for name in re.findall(
            r"CREATE(?:\s+OR\s+REPLACE)?\s+FUNCTION\s+store\.([a-z_]+)\s*\(",
            block,
            re.I,
        ):
            functions[name] = version
        for name in re.findall(r"CREATE\s+TYPE\s+store\.([a-z_]+)", block, re.I):
            types[name] = version

    assigned: list[list[str]] = [[] for _ in range(7)]
    comments = [
        line for line in source.splitlines()
        if line.lstrip().startswith("COMMENT ON ")
    ]
    for line in comments:
        version = None
        match = re.match(r"COMMENT ON SCHEMA store\b", line, re.I)
        if match:
            version = 1
        elif re.match(r"COMMENT ON EXTENSION (pgcrypto|citext|btree_gist)\b", line, re.I):
            version = 1
        elif match := re.match(r"COMMENT ON TYPE store\.([a-z_]+)", line, re.I):
            version = types.get(match.group(1))
        elif match := re.match(r"COMMENT ON TABLE store\.([a-z_]+)", line, re.I):
            version = tables.get(match.group(1))
        elif match := re.match(r"COMMENT ON COLUMN store\.([a-z_]+)\.([a-z_]+)", line, re.I):
            version = tables.get(match.group(1))
        elif match := re.match(r"COMMENT ON FUNCTION store\.([a-z_]+)\s*\(", line, re.I):
            version = functions.get(match.group(1))

        if version is None:
            raise ValueError(f"Unmapped COMMENT statement: {line}")
        assigned[version - 1].append(line)

    expected_counts = [60, 63, 32, 81, 59, 5, 3]
    actual_counts = [len(group) for group in assigned]
    if len(comments) != 303 or actual_counts != expected_counts:
        raise ValueError(
            f"COMMENT distribution changed: total={len(comments)}, "
            f"versions={actual_counts}, expected total=303/{expected_counts}"
        )
    return assigned

def generate() -> tuple[dict[str, str], str, dict[str, str]]:
    source_bytes = load_pinned_source()
    source_hash = sha256(source_bytes)
    if source_hash != EXPECTED_SOURCE_SHA256:
        raise ValueError(
            "Pinned source SHA-256 mismatch: "
            f"expected {EXPECTED_SOURCE_SHA256}, got {source_hash}"
        )
    source = source_bytes.decode("utf-8")
    blocks = [match.strip() for match in BLOCK_RE.findall(source)]
    if len(blocks) != 7:
        raise ValueError(f"Expected exactly 7 BEGIN/COMMIT blocks, found {len(blocks)}")

    schema_lines = re.findall(
        r"(?m)^\s*CREATE SCHEMA IF NOT EXISTS store;\s*$", source
    )
    if len(schema_lines) != 1:
        raise ValueError("Expected exactly one standalone CREATE SCHEMA statement")

    # All source text outside the seven transaction blocks must be comments,
    # the one schema statement, or COMMENT ON statements.
    outside = BLOCK_RE.sub("\n", source)
    outside = re.sub(
        r"(?m)^\s*CREATE SCHEMA IF NOT EXISTS store;\s*$", "", outside
    )
    outside = re.sub(r"(?m)^\s*COMMENT ON .*;\s*$", "", outside)
    outside = re.sub(r"/\*.*?\*/", "", outside, flags=re.DOTALL)
    outside = re.sub(r"(?m)^\s*--.*$", "", outside)
    if outside.strip():
        raise ValueError(f"Unexpected SQL outside approved blocks:\n{outside.strip()}")

    extension_lines = [
        line.strip()
        for line in blocks[0].splitlines()
        if re.match(r"(?i)^\s*CREATE EXTENSION IF NOT EXISTS ", line)
    ]
    expected_extensions = [
        "CREATE EXTENSION IF NOT EXISTS pgcrypto;",
        "CREATE EXTENSION IF NOT EXISTS citext SCHEMA store;",
        "CREATE EXTENSION IF NOT EXISTS btree_gist;",
    ]
    if extension_lines != expected_extensions:
        raise ValueError(
            f"Unexpected V1 extension sequence or citext schema: {extension_lines}"
        )
    first_object = re.search(
        r"(?im)^\s*CREATE\s+(?:TYPE|TABLE|FUNCTION|OR REPLACE FUNCTION)\b",
        blocks[0],
    )
    if not first_object:
        raise ValueError("V1 has no database object definitions")
    last_extension = max(
        blocks[0].lower().find(line.lower()) for line in expected_extensions
    )
    if last_extension < 0 or last_extension > first_object.start():
        raise ValueError("An extension appears after a V1 database object")

    assigned = classify_comments(source, blocks)
    note_match = V7_NOTE_RE.search(source)
    if not note_match:
        raise ValueError("The V7 resulting-contract note was not found")
    v7_note = note_match.group(0)

    migrations: dict[str, str] = {}
    for index, name in enumerate(LEGACY_NAMES):
        content = (
            "CREATE SCHEMA IF NOT EXISTS store;\n\n" if index == 0 else ""
        ) + blocks[index] + "\n"
        if index == 6:
            content += "\n" + v7_note + "\n"
        if assigned[index]:
            content += "\n" + "\n".join(assigned[index]) + "\n"
        if re.search(r"(?im)^\s*(BEGIN|COMMIT);\s*$", content):
            raise ValueError(f"Transaction wrapper leaked into {name}")
        migrations[name] = content

    if not migrations[LEGACY_NAMES[0]].startswith(
        "CREATE SCHEMA IF NOT EXISTS store;\n\nCREATE EXTENSION IF NOT EXISTS pgcrypto;"
    ):
        raise ValueError("V1 must start with schema, then extensions, before objects")

    v8_source_bytes = load_pinned_source(V8_SOURCE_COMMIT, V8_SOURCE_PATH)
    v8_source_hash = sha256(v8_source_bytes)
    if v8_source_hash != EXPECTED_V8_SOURCE_SHA256:
        raise ValueError(
            "Pinned V8 source SHA-256 mismatch: "
            f"expected {EXPECTED_V8_SOURCE_SHA256}, got {v8_source_hash}"
        )
    v8_source = v8_source_bytes.decode("utf-8")
    v8_blocks = [match.strip() for match in BLOCK_RE.findall(v8_source)]
    if len(v8_blocks) != 1:
        raise ValueError(f"Expected exactly 1 V8 BEGIN/COMMIT block, found {len(v8_blocks)}")
    if v8_blocks[0] != "ALTER TYPE store.user_role ADD VALUE IF NOT EXISTS 'EDITOR';":
        raise ValueError("V8 source must contain only the approved EDITOR enum addition")
    outside_v8 = BLOCK_RE.sub("", v8_source)
    outside_v8 = re.sub(r"(?m)^\s*--.*$", "", outside_v8)
    if outside_v8.strip():
        raise ValueError("Unexpected SQL outside the V8 transaction block")
    migrations[V8_NAME] = v8_blocks[0] + "\n"

    v9_source_bytes = load_pinned_source(V9_SOURCE_COMMIT, V9_SOURCE_PATH)
    v9_source_hash = sha256(v9_source_bytes)
    if v9_source_hash != EXPECTED_V9_SOURCE_SHA256:
        raise ValueError(
            "Pinned V9 source SHA-256 mismatch: "
            f"expected {EXPECTED_V9_SOURCE_SHA256}, got {v9_source_hash}"
        )
    v9_source = v9_source_bytes.decode("utf-8")
    v9_blocks = [match.strip() for match in BLOCK_RE.findall(v9_source)]
    if len(v9_blocks) != 1:
        raise ValueError(f"Expected exactly 1 V9 BEGIN/COMMIT block, found {len(v9_blocks)}")
    outside_v9 = BLOCK_RE.sub("", v9_source)
    outside_v9 = re.sub(r"(?m)^\s*--.*$", "", outside_v9)
    if outside_v9.strip():
        raise ValueError("Unexpected SQL outside the V9 transaction block")
    if "'EDITOR'" not in v9_blocks[0] or "CREATE TABLE store.permissions" not in v9_blocks[0]:
        raise ValueError("V9 source must contain the approved EDITOR role mapping and permissions schema")
    migrations[V9_NAME] = v9_blocks[0] + "\n"

    v10_source_bytes = load_pinned_source(V10_SOURCE_COMMIT, V10_SOURCE_PATH)
    v10_source_hash = sha256(v10_source_bytes)
    if v10_source_hash != EXPECTED_V10_SOURCE_SHA256:
        raise ValueError(
            "Pinned V10 source SHA-256 mismatch: "
            f"expected {EXPECTED_V10_SOURCE_SHA256}, got {v10_source_hash}"
        )
    v10_source = v10_source_bytes.decode("utf-8")
    v10_blocks = [match.strip() for match in BLOCK_RE.findall(v10_source)]
    if len(v10_blocks) != 1:
        raise ValueError(f"Expected exactly 1 V10 BEGIN/COMMIT block, found {len(v10_blocks)}")
    outside_v10 = BLOCK_RE.sub("", v10_source)
    outside_v10 = re.sub(r"(?m)^\\s*--.*$", "", outside_v10)
    if outside_v10.strip():
        raise ValueError("Unexpected SQL outside the V10 transaction block")
    expected_v10 = (
        "ALTER TABLE store.users\\n"
        "    ADD COLUMN must_change_password boolean NOT NULL DEFAULT false,\\n"
        "    ADD COLUMN token_version bigint NOT NULL DEFAULT 0;"
    )
    if v10_blocks[0] != expected_v10:
        raise ValueError("V10 source must contain only the approved admin password-state columns")
    migrations[V10_NAME] = v10_blocks[0] + "\\n"

    hashes = {
        name: sha256(content.encode("utf-8"))
        for name, content in migrations.items()
    }
    if hashes[V8_NAME] != EXPECTED_V8_MIGRATION_HASH:
        raise ValueError(
            f"Immutable V8 migration hash changed: {hashes[V8_NAME]} != {EXPECTED_V8_MIGRATION_HASH}"
        )
    if hashes[V10_NAME] != EXPECTED_V10_MIGRATION_HASH:
        raise ValueError(f"Immutable V10 migration hash changed: {hashes[V10_NAME]} != {EXPECTED_V10_MIGRATION_HASH}")
    for name, expected_hash in EXPECTED_LEGACY_HASHES.items():
        if hashes[name] != expected_hash:
            raise ValueError(
                f"Immutable V1-V7 migration hash changed for {name}: "
                f"{hashes[name]} != {expected_hash}"
            )
    lock_lines = [
        "schema_version: 1",
        f"source_repo: {SOURCE_REPO}",
        f"source_commit: {SOURCE_COMMIT}",
        f"source_path: {SOURCE_PATH}",
        f"source_sha256: {source_hash}",
        f"v8_source_commit: {V8_SOURCE_COMMIT}",
        f"v8_source_path: {V8_SOURCE_PATH}",
        f"v8_source_sha256: {v8_source_hash}",
        f"v9_source_commit: {V9_SOURCE_COMMIT}",
        f"v9_source_path: {V9_SOURCE_PATH}",
        f"v9_source_sha256: {v9_source_hash}",
        f"v10_source_commit: {V10_SOURCE_COMMIT}",
        f"v10_source_path: {V10_SOURCE_PATH}",
        f"v10_source_sha256: {v10_source_hash}",
        "migration_count: 10",
        "migrations:",
        *[f"  {name}: {hashes[name]}" for name in NAMES],
    ]
    lock = "\n".join(lock_lines) + "\n"
    return migrations, lock, hashes

def verify_hashes(migrations: dict[str, str], expected: dict[str, str]) -> None:
    for name, content in migrations.items():
        actual = sha256(content.encode("utf-8"))
        if actual != expected[name]:
            raise ValueError(f"SHA-256 mismatch for {name}: {actual} != {expected[name]}")

def write_outputs(migrations: dict[str, str], lock: str) -> None:
    MIGRATION_DIR.mkdir(parents=True, exist_ok=True)
    existing = {path.name for path in MIGRATION_DIR.glob("V*.sql")}
    unexpected = existing - set(NAMES)
    if unexpected:
        raise ValueError(f"Refusing to overwrite with unexpected migrations: {sorted(unexpected)}")
    for name, content in migrations.items():
        (MIGRATION_DIR / name).write_text(content, encoding="utf-8", newline="\n")
    LOCK_PATH.parent.mkdir(parents=True, exist_ok=True)
    LOCK_PATH.write_text(lock, encoding="utf-8", newline="\n")

def check_outputs(migrations: dict[str, str], lock: str) -> None:
    actual_names = sorted(path.name for path in MIGRATION_DIR.glob("V*.sql"))
    if actual_names != sorted(NAMES):
        raise ValueError(f"Expected exactly {len(NAMES)} migration files; found {actual_names}")
    for name, expected in migrations.items():
        path = MIGRATION_DIR / name
        actual = path.read_text(encoding="utf-8")
        if actual != expected:
            raise ValueError(f"Generated migration differs from pinned source: {path}")
    actual_lock = LOCK_PATH.read_text(encoding="utf-8") if LOCK_PATH.exists() else ""
    if actual_lock != lock:
        diff = "".join(difflib.unified_diff(
            actual_lock.splitlines(keepends=True),
            lock.splitlines(keepends=True),
            fromfile="backend/db-source.lock",
            tofile="regenerated lock",
        ))
        print(diff, file=sys.stderr)
        raise ValueError("backend/db-source.lock does not match regenerated source and migration hashes")
    print("Verified pinned V1-V7, V8, V9 and V10 sources and all 10 migration SHA-256 values.")

def run_self_test(migrations: dict[str, str], hashes: dict[str, str]) -> None:
    for name, old, new in (
        (LEGACY_NAMES[0], "CREATE SCHEMA", "CREATE XCHEMA"),
        (V8_NAME, "EDITOR", "EDIT0R"),
        (V9_NAME, "PRODUCT_READ", "PRODUCT_RE4D"),
        (V10_NAME, "token_version", "token_versi0n"),
    ):
        tampered = dict(migrations)
        tampered[name] = tampered[name].replace(old, new, 1)
        try:
            verify_hashes(tampered, hashes)
        except ValueError:
            print(f"Tamper self-test passed for {name}: modified content is rejected.")
        else:
            raise AssertionError(f"Tamper self-test failed for {name}: modified migration was accepted")

def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="verify checked-in migrations and lock")
    parser.add_argument("--self-test", action="store_true", help="prove a changed migration fails hash verification")
    args = parser.parse_args()
    try:
        migrations, lock, hashes = generate()
        if args.check:
            check_outputs(migrations, lock)
        else:
            write_outputs(migrations, lock)
            print("Generated 10 Flyway migrations and backend/db-source.lock.")
        if args.self_test:
            run_self_test(migrations, hashes)
    except (OSError, subprocess.CalledProcessError, UnicodeError, ValueError) as error:
        print(f"ERROR: {error}", file=sys.stderr)
        return 1
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
