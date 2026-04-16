import os
import re

TARGET_DIR = r'F:\giteeProject\ai-cloud-plus\services\workflow-service\workflow-service\src\main\java'

def fix_file(filepath):
    try:
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()

        original_content = content

        # 1. Remove manual Logger imports
        content = re.sub(r'import org\.slf4j\.Logger;\s*', '', content)
        content = re.sub(r'import org\.slf4j\.LoggerFactory;\s*', '', content)

        # 2. Remove manual Logger field declarations
        content = re.sub(r'\s*private static final Logger log = LoggerFactory\.getLogger\(.*?\);\s*', '\n', content)

        # 3. Fix corrupted class definitions
        class_match = re.search(r'class\s+(\w+)', content)
        if class_match:
            class_name = class_match.group(1)
            
            # Fix "public n" corruption
            # Matches: public n ... class ClassName ...
            # We replace everything from "public n" up to the opening brace "{" with a clean definition
            
            # Regex to find the corrupted block and replace it
            content = re.sub(
                r'public\s+n.*?(class\s+' + class_name + r'.*?)\{',
                r'@Slf4j\npublic class ' + class_name + r' {',
                content,
                flags=re.DOTALL
            )
            
            # If the above didn't catch it, try to find "public n" and replace until the next logical block.
            if 'public n' in content:
                content = re.sub(
                    r'public\s+n[^{]*',
                    f'@Slf4j\npublic class {class_name} ',
                    content
                )

        # 4. Ensure @Slf4j import exists if annotation is present
        if '@Slf4j' in content and 'import lombok.extern.slf4j.Slf4j;' not in content:
            content = re.sub(r'(package\s+[^;]+;)', r'\1\n\nimport lombok.extern.slf4j.Slf4j;', content)

        if content != original_content:
            with open(filepath, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"[FIXED] {os.path.relpath(filepath, TARGET_DIR)}")
        else:
            print(f"[OK] {os.path.relpath(filepath, TARGET_DIR)}")

    except Exception as e:
        print(f"[ERROR] {filepath}: {e}")

# Walk through directory
for root, dirs, files in os.walk(TARGET_DIR):
    for file in files:
        if file.endswith('.java'):
            fix_file(os.path.join(root, file))

print("Done!")
