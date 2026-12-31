#!/usr/bin/env python3
"""从运行中服务的 Swagger / OpenAPI 文档查询接口定义。

用法：
  python swagger_doc.py groups [--base URL]
  python swagger_doc.py list   [--base URL] [--group NAME]
  python swagger_doc.py search <关键字> [--base URL] [--group NAME]
  python swagger_doc.py show   <路径 | 方法 路径> [--base URL] [--group NAME] [--raw]

默认 base：http://127.0.0.1:8088
支持 Swagger 2.0（/swagger-resources + /swagger/v2?group=xxx）与 OpenAPI 3（/v3/api-docs）。
"""
import json
import sys
import urllib.request

DEFAULT_BASE = 'http://127.0.0.1:8088'
HTTP_METHODS = ('get', 'post', 'put', 'delete', 'patch', 'head', 'options', 'trace')

if hasattr(sys.stdout, 'reconfigure'):
    sys.stdout.reconfigure(encoding='utf-8')


def out(text=''):
    print(text)


def get_json(url):
    req = urllib.request.Request(url, headers={'Accept': 'application/json'})
    with urllib.request.urlopen(req, timeout=20) as resp:
        return json.loads(resp.read().decode('utf-8', 'replace'))


def fetch_groups(base):
    """返回 [(name, doc_url)]。"""
    try:
        res = get_json(base + '/swagger-resources')
        groups = []
        for g in res:
            url = g.get('url') or g.get('location') or ''
            if not url:
                continue
            if not url.startswith('http'):
                url = base + '/' + url.lstrip('/')
            groups.append((g.get('name') or url, url))
        if groups:
            return groups
    except Exception:
        pass
    for path in ('/v3/api-docs', '/v2/api-docs'):
        try:
            get_json(base + path)
            return [('default', base + path)]
        except Exception:
            continue
    return []


def load_docs(base, group=None):
    groups = fetch_groups(base)
    if not groups:
        sys.exit(f'未找到 Swagger 文档：{base}/swagger-resources、/v3/api-docs 均不可用（服务是否已启动？）')
    if group:
        g = group.lower()
        groups = [x for x in groups if g in (x[0] or '').lower() or g in x[1].lower()]
        if not groups:
            sys.exit(f'未找到分组 "{group}"，可用分组见 groups 命令')
    return [(name, get_json(url)) for name, url in groups]


def defs_of(doc):
    return doc.get('definitions') or (doc.get('components') or {}).get('schemas') or {}


def iter_ops(doc):
    for path, item in (doc.get('paths') or {}).items():
        if not isinstance(item, dict):
            continue
        for method, op in item.items():
            if method.lower() in HTTP_METHODS and isinstance(op, dict):
                yield method.upper(), path, op


def ref_name(ref):
    return ref.split('/')[-1] if ref else ''


def print_schema(doc, schema, indent='  ', depth=0, seen=frozenset()):
    if not schema:
        return
    if '$ref' in schema:
        name = ref_name(schema['$ref'])
        if name in seen or depth > 3:
            out(f'{indent}<{name}> ...')
            return
        out(f'{indent}{name}:')
        print_schema(doc, defs_of(doc).get(name, {}), indent + '  ', depth + 1, seen | {name})
        return
    t = schema.get('type')
    if t == 'array':
        items = schema.get('items') or {}
        name = ref_name(items.get('$ref', ''))
        if name:
            out(f'{indent}[{name}]:')
            print_schema(doc, items, indent + '  ', depth, seen)
        else:
            out(f'{indent}[{items.get("type", "")}]')
        return
    props = schema.get('properties')
    if props:
        for pname, p in props.items():
            desc = (p.get('description') or '').replace('\n', ' ')
            if '$ref' in p:
                name = ref_name(p['$ref'])
                out(f'{indent}- {pname}: {name} {desc}'.rstrip())
                if depth < 2 and name not in seen:
                    print_schema(doc, p, indent + '    ', depth + 1, seen)
            elif p.get('type') == 'array':
                item = p.get('items') or {}
                name = ref_name(item.get('$ref', ''))
                out(f'{indent}- {pname}: [{name or item.get("type", "")}] {desc}'.rstrip())
                if name and depth < 2 and name not in seen:
                    print_schema(doc, item, indent + '    ', depth + 1, seen)
            else:
                out(f'{indent}- {pname}: {p.get("type", "")} {desc}'.rstrip())
        return
    out(f'{indent}{t or ""}')


def show_op(doc, name, method, path, op, raw=False):
    out('=' * 60)
    out(f'{method} {path}')
    if raw:
        out(json.dumps(op, ensure_ascii=False, indent=2))
        return
    out(f'分组: {name}')
    summary = op.get('summary') or ''
    if summary:
        out(f'摘要: {summary}')
    desc = (op.get('description') or '').strip()
    if desc and desc != summary:
        out(f'说明: {desc}')
    tags = op.get('tags') or []
    if tags:
        out('标签: ' + ', '.join(tags))
    body_schema = None
    params = op.get('parameters') or []
    query_params = [p for p in params if p.get('in') != 'body']
    for p in params:
        if p.get('in') == 'body':
            body_schema = p.get('schema')
    if query_params:
        out('参数:')
        for p in query_params:
            t = p.get('type') or (p.get('schema') or {}).get('type') or ''
            req = '必填' if p.get('required') else '可选'
            d = (p.get('description') or '').replace('\n', ' ')
            out(f'  - [{p.get("in")}] {p.get("name")}: {t} ({req}) {d}'.rstrip())
    rb = op.get('requestBody')
    if rb:
        for _, c in (rb.get('content') or {}).items():
            body_schema = c.get('schema')
            break
    if body_schema:
        out('请求体:')
        print_schema(doc, body_schema, '  ')
    for code, r in (op.get('responses') or {}).items():
        out(f'响应 {code}:')
        d = (r.get('description') or '').strip()
        if d:
            out('  说明: ' + d)
        schema = r.get('schema')
        if not schema:
            for _, c in (r.get('content') or {}).items():
                schema = c.get('schema')
                break
        if schema:
            print_schema(doc, schema, '  ')


def normalize_target(t):
    # Git Bash (MSYS) 会把 /api/xxx 自动转成 C:/Program Files/Git/api/xxx，这里还原
    for marker in ('/Git/', '\\Git\\'):
        if marker in t:
            t = '/' + t.split(marker, 1)[1]
    if not t.startswith('/'):
        t = '/' + t
    return t


def parse_args(argv):
    base, group, raw, rest = DEFAULT_BASE, None, False, []
    i = 0
    while i < len(argv):
        a = argv[i]
        if a == '--base' and i + 1 < len(argv):
            base = argv[i + 1].rstrip('/')
            i += 2
        elif a == '--group' and i + 1 < len(argv):
            group = argv[i + 1]
            i += 2
        elif a == '--raw':
            raw = True
            i += 1
        else:
            rest.append(a)
            i += 1
    return base, group, raw, rest


def main():
    base, group, raw, rest = parse_args(sys.argv[1:])
    if not rest:
        sys.exit(__doc__)
    cmd = rest[0].lower()

    if cmd == 'groups':
        for name, url in fetch_groups(base):
            out(f'{name}\t{url}')
        return

    docs = load_docs(base, group)

    if cmd == 'list':
        for name, doc in docs:
            out(f'# 分组: {name}（basePath: {doc.get("basePath") or "/"}）')
            for method, path, op in iter_ops(doc):
                out(f'{method:6} {path}  {op.get("summary") or ""}'.rstrip())
        return

    if cmd == 'search':
        if len(rest) < 2:
            sys.exit('用法: search <关键字> [--base URL] [--group NAME]')
        kw = rest[1].lower()
        hit = 0
        for name, doc in docs:
            for method, path, op in iter_ops(doc):
                text = ' '.join([
                    path, method, op.get('summary') or '', op.get('description') or '',
                    ' '.join(op.get('tags') or []), op.get('operationId') or '',
                ]).lower()
                if kw in text:
                    hit += 1
                    out(f'{method:6} {path}  {op.get("summary") or ""}'.rstrip())
        if not hit:
            out('（无匹配）')
        return

    if cmd == 'show':
        if len(rest) < 2:
            sys.exit('用法: show <路径 | 方法 路径> [--base URL] [--group NAME] [--raw]')
        method = None
        target = rest[1]
        if len(rest) >= 3 and rest[1].upper() in [m.upper() for m in HTTP_METHODS]:
            method = rest[1].upper()
            target = rest[2]
        target = target.split('?')[0].rstrip('/') or '/'
        target = normalize_target(target)
        hit = 0
        for name, doc in docs:
            for m, path, op in iter_ops(doc):
                if path.rstrip('/') == target and (method is None or m == method):
                    hit += 1
                    show_op(doc, name, m, path, op, raw)
        if not hit:
            out(f'未找到接口：{target}（可用 search 或 list 查看全部接口）')
        return

    sys.exit(f'未知命令: {cmd}\n{__doc__}')


if __name__ == '__main__':
    main()
