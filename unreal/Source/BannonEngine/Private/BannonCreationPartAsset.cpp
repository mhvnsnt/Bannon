// Copyright BANNON.
#include "BannonCreationPartAsset.h"

void UCreationPartAsset::FillFromRow(const FBannonCreationPartRow& Row)
{
	ItemID = Row.ItemID;
	DisplayName = Row.DisplayName;
	Category = Row.Category;
	Gender = Row.Gender;
	SourceGame = Row.SourceGame;
	SourcePartId = Row.SourcePartId;
	SourcePath = Row.SourcePath;
	PartMesh = Row.PartMesh;
	Format = Row.Format;
	bAllowsLayering = Row.bAllowsLayering;
	MaxLayerCount = Row.MaxLayerCount;
	MaterialVariants = Row.MaterialVariants;
	SlotTags = Row.SlotTags;
	DecodeStatus = Row.DecodeStatus;
}
