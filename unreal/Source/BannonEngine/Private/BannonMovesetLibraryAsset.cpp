// Copyright BANNON.
#include "BannonMovesetLibraryAsset.h"

void UMovesetLibraryAsset::FillFromRow(const FBannonMoveRow& Row)
{
    MoveID = Row.MoveID;
    PositionGroup = Row.PositionGroup;
    MoveClass = Row.MoveClass;
    MoveMontage = Row.MoveMontage;
    StunContribution = Row.StunContribution;
    bIsChainWrestlingTrigger = Row.bIsChainWrestlingTrigger;
    DamageType = Row.DamageType;
    StaminaCost = Row.StaminaCost;
    RequiredTechnicalSkill = Row.RequiredTechnicalSkill;
    DisplayName = Row.DisplayName;
    Power = Row.Power;
    Styles = Row.Styles;
    EngineKey = Row.EngineKey;
    EngineKind = Row.EngineKind;
    FromPosition = Row.FromPosition;
    Description = Row.Description;
    bDirty = Row.bDirty;
    bShowmanship = Row.bShowmanship;
    TauntKind = Row.TauntKind;
    Limb = Row.Limb;
    RequiredOpponentState = Row.RequiredOpponentState;
    RequiredFacing = Row.RequiredFacing;
    RequiredLocation = Row.RequiredLocation;
    DirectionalVariant = Row.DirectionalVariant;
    UnlockState = Row.UnlockState;
    PreviewThumbnail = Row.PreviewThumbnail;
    AnimRefName = Row.AnimRefName;
    SourceGame = Row.SourceGame;
    SourceMoveId = Row.SourceMoveId;
    AnimId = Row.AnimId;
    AnimFileId = Row.AnimFileId;
    AnimConfidence = Row.AnimConfidence;
    DamageIndex = Row.DamageIndex;
    SpiritGain = Row.SpiritGain;
    SpiritDrain = Row.SpiritDrain;
    BloodChance = Row.BloodChance;
    KOChance = Row.KOChance;
    HeadDamage = Row.HeadDamage;
    BodyDamage = Row.BodyDamage;
    ArmDamage = Row.ArmDamage;
    LegDamage = Row.LegDamage;
    MoveType = Row.MoveType;
    AkiMenuLabel = Row.AkiMenuLabel;
    GrappleScenePath = Row.GrappleScenePath;
}
