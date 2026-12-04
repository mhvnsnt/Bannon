import sys
sys.path.insert(0, "/home/hatch/workspace/creator-vpw2-renders/tools")
import extract_models
DB = "/home/hatch/workspace/no-mercy-reextract/full-rom/reference/vpwstudio/VPWStudio/VPWStudio/FileTableDB/VPW2.txt"
OUT = "/home/hatch/workspace/creator-vpw2-renders/models"
sys.argv = ["extract_models", DB, OUT]
extract_models.main()
