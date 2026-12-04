import json, base64

d = json.load(open('/home/hatch/workspace/bannon-canon-rulings/why328.json'))
raw = base64.b64decode(d['content']).decode('utf-8')
old = '- **Why:** 天山 reads "heavenly mountain" (02Ver); thin entry, so the name plays on the sky-high peak without reusing the ring name.'
new = '- **Why:** 天山 reads "heavenly mountain" (02Ver); thin entry, so the name plays on his Anaconda Vice submission hold without reusing the ring name.'
assert raw.count(old) == 1, f"old line count: {raw.count(old)}"
out = raw.replace(old, new)
json.dump({'sha': d['sha'], 'content_b64': base64.b64encode(out.encode('utf-8')).decode()},
          open('/home/hatch/workspace/bannon-canon-rulings/why328_new.json', 'w'))
print("replaced ok")
