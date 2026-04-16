import os
import re

TARGET_DIR = r'F:\giteeProject\ai-cloud-plus\services\workflow-service\workflow-service\src\main\java'

def fix_file(filepath):
    try:
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()

        original_content = content

        # 1. Fix "public n" syntax error (corrupted class definition)
        # Pattern: public n ... class ClassName ...
        class_match = re.search(r'class\s+(\w+)', content)
        if class_match:
            class_name = class_match.group(1)
            # Replace "public n" block with clean class def + @Slf4j
            # We look for "public n" followed by anything up to "{"
            content = re.sub(
                r'public\s+n.*?(class\s+' + class_name + r'.*?)\{',
                r'@Slf4j\npublic class ' + class_name + r' {',
                content,
                flags=re.DOTALL
            )
            # Also handle cases where "public n" is just before class name
            if 'public n' in content:
                 content = re.sub(
                    r'public\s+n[^{]*',
                    f'@Slf4j\npublic class {class_name} ',
                    content
                )

        # 2. Add @Slf4j if log is used but annotation is missing
        # Check if log is used (log.info, log.error, etc.)
        if re.search(r'\blog\.(info|error|warn|debug|trace)\b', content):
            # Check if @Slf4j is already there
            if '@Slf4j' not in content:
                # Add import
                if 'import lombok.extern.slf4j.Slf4j;' not in content:
                    # Find package line
                    pkg_match = re.search(r'(package\s+[^;]+;)', content)
                    if pkg_match:
                        content = content.replace(pkg_match.group(1), pkg_match.group(1) + '\n\nimport lombok.extern.slf4j.Slf4j;')
                    else:
                        content = 'import lombok.extern.slf4j.Slf4j;\n' + content
                
                # Add annotation before class definition
                # Find class definition
                cls_match = re.search(r'((?:public|private|protected|abstract|final|\s)*class\s+\w+)', content)
                if cls_match:
                    # Insert @Slf4j before the class definition
                    # But be careful not to duplicate if it's already there (checked above)
                    # We need to find the start of the class definition line
                    start_idx = cls_match.start()
                    # Check if there are already annotations
                    # Simple approach: insert before the class keyword match
                    content = content[:start_idx] + '@Slf4j\n' + content[start_idx:]

        if content != original_content:
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"[FIXED] {os.path.relpath(filepath, TARGET_DIR)}")
        else:
            # print(f"[OK] {os.path.relpath(filepath, TARGET_DIR)}")
            pass

    except Exception as e:
        print(f"[ERROR] {filepath}: {e}")

# Walk through directory
for root, dirs, files in os.walk(TARGET_DIR):
    for file in files:
        if file.endswith('.java'):
            fix_file(os.path.join(root, file))

print("Done!")
