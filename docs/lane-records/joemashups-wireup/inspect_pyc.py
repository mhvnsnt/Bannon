#!/usr/bin/env python3
"""Inspect a .pyc WITHOUT executing it.

Loads the code object via marshal (deserialization only, no execution)
and dumps: every nested code object name + arg names, string constants,
and referenced names. This reveals a module's API and format knowledge
(struct formats, magics, field names) without running any bytecode.
"""
import marshal
import sys
import types


def walk(code, depth=0, out=None):
    if out is None:
        out = []
    indent = "  " * depth
    args = ", ".join(code.co_varnames[: code.co_argcount])
    out.append(f"{indent}CODE {code.co_name}({args})  file={code.co_filename}:{code.co_firstlineno}")
    strs = []
    nums = []
    for c in code.co_consts:
        if isinstance(c, types.CodeType):
            continue
        if isinstance(c, str) and c:
            strs.append(c)
        elif isinstance(c, (int, float)) and not isinstance(c, bool):
            nums.append(c)
    if strs:
        out.append(f"{indent}  strings: {strs}")
    if nums:
        out.append(f"{indent}  numbers: {nums}")
    if code.co_names:
        out.append(f"{indent}  names: {list(code.co_names)}")
    for c in code.co_consts:
        if isinstance(c, types.CodeType):
            walk(c, depth + 1, out)
    return out


def main(path):
    data = open(path, "rb").read()
    print(f"# {path}  ({len(data)} bytes, magic={data[:4].hex()})")
    code = marshal.loads(data[16:])
    for line in walk(code):
        print(line)


if __name__ == "__main__":
    main(sys.argv[1])
