# -*- coding: utf-8 -*-
import os

# Define the root of the workspace
root_dir = os.getcwd()

# Files we care about
extensions = (
    '.vue', '.ts', '.js', '.json', '.html', '.css', '.scss',
    '.java', '.xml', '.yml', '.yaml', '.properties',
    '.sql', '.md', '.txt',
    '.py', '.bat', '.ps1'
)

# Headers/Folders to skip
ignore_dirs = {
    '.git', 'node_modules', 'target', 'dist', 
    '.idea', '.vscode', '__pycache__', '.mvn', 
    'wrapper', 'bin', 'obj'
}

print(f'Starting comprehensive encoding fix for root: {root_dir}')

count = 0

for root, dirs, files in os.walk(root_dir):
    # Modify dirs in-place to skip ignored directories
    dirs[:] = [d for d in dirs if d not in ignore_dirs]
    
    for file in files:
        if file.lower().endswith(extensions):
            file_path = os.path.join(root, file)
            
            try:
                # Read raw bytes
                with open(file_path, 'rb') as f:
                    raw_data = f.read()
                
                content = None
                needs_write = False
                source_encoding = 'unknown'

                # 1. Try UTF-8
                try:
                    content = raw_data.decode('utf-8')
                    source_encoding = 'utf-8'
                    # Optional: Remove BOM if present
                    if content.startswith('\ufeff'):
                        content = content[1:]
                        needs_write = True # Write back without BOM
                except UnicodeDecodeError:
                    # 2. Try GB18030 (Common in Chinese Windows, superset of GBK)
                    try:
                        content = raw_data.decode('gb18030')
                        source_encoding = 'gb18030'
                        needs_write = True # Need to convert to UTF-8
                    except UnicodeDecodeError:
                        # 3. Try ISO-8859-1 (Fallback, usually not what we want for Chinese, but good for pure binary-ish text)
                        # Actually skipping is safer than corrupting chinese.
                        try:
                           # Try detected from chardet if we had it, but we don't.
                           # Let's try CP1252
                           content = raw_data.decode('cp1252')
                           # Use heuristics: if it decodes but produces garbage, tough luck.
                           # But usually if it fails UTF-8 and GBK, it's likely binary or some other encoding.
                           # For this user context, if it's not UTF8/GBK, we might just skip.
                           pass
                        except:
                            pass
                        
                        print(f"Skipping {file}: Could not decode as UTF-8 or GB18030")
                        continue
                
                if needs_write:
                    with open(file_path, 'w', encoding='utf-8') as f:
                        f.write(content)
                    print(f"Fixed [{source_encoding} -> utf-8]: {file_path}")
                    count += 1
                
            except Exception as e:
                print(f"Error processing {file}: {e}")

print(f"Done. Converted {count} files to UTF-8.")
