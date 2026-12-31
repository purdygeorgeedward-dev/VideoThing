# Print "x y" of the first UI element matching the query in a uiautomator dump.
# Query: plain text, "id:name" for a resource id, or "desc:text" for a content description.
import re
import sys
import xml.etree.ElementTree as ET

query = sys.argv[2]
for node in ET.parse(sys.argv[1]).iter('node'):
    if query.startswith('id:'):
        hit = node.get('resource-id', '').endswith('/' + query[3:])
    elif query.startswith('desc:'):
        hit = node.get('content-desc', '') == query[5:]
    else:
        hit = node.get('text', '').lower() == query.lower() or node.get('content-desc', '').lower() == query.lower()
    if hit:
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', node.get('bounds')))
        print((x1 + x2) // 2, (y1 + y2) // 2)
        sys.exit(0)
sys.exit(1)
