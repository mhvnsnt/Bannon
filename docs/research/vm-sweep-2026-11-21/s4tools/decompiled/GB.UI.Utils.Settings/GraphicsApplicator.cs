using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;

namespace GB.UI.Utils.Settings;

[Cpp2IlInjected.Token(Token = "0x2000753")]
public class GraphicsApplicator : OptionsMenu
{
	[Cpp2IlInjected.Token(Token = "0x2000754")]
	public enum QualitySetting
	{
		[Cpp2IlInjected.Token(Token = "0x400258E")]
		TextureQuality,
		[Cpp2IlInjected.Token(Token = "0x400258F")]
		AnisotropicFiltering,
		[Cpp2IlInjected.Token(Token = "0x4002590")]
		PostAntialiasing,
		[Cpp2IlInjected.Token(Token = "0x4002591")]
		VSync,
		[Cpp2IlInjected.Token(Token = "0x4002592")]
		FramerateCap,
		[Cpp2IlInjected.Token(Token = "0x4002593")]
		Shadows,
		[Cpp2IlInjected.Token(Token = "0x4002594")]
		AmbientOcclusion,
		[Cpp2IlInjected.Token(Token = "0x4002595")]
		ScreenSpaceReflection,
		[Cpp2IlInjected.Token(Token = "0x4002596")]
		Grain,
		[Cpp2IlInjected.Token(Token = "0x4002597")]
		DepthOfField,
		[Cpp2IlInjected.Token(Token = "0x4002598")]
		Bloom,
		[Cpp2IlInjected.Token(Token = "0x4002599")]
		ChromaticAberration,
		[Cpp2IlInjected.Token(Token = "0x400259A")]
		Vignette
	}

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4002579")]
	[SerializeField]
	private IntOptionHandler resolutionOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400257A")]
	[SerializeField]
	private IntOptionHandler screenModeOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400257B")]
	[SerializeField]
	private IntOptionHandler qualityOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400257C")]
	[SerializeField]
	private IntOptionHandler textureQualityOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400257D")]
	[SerializeField]
	private BoolOptionHandler anisotropicFilteringOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x400257E")]
	[SerializeField]
	private IntOptionHandler postAntialiasingOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x400257F")]
	[SerializeField]
	private BoolOptionHandler vsyncOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002580")]
	[SerializeField]
	private IntOptionHandler framerateCapOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002581")]
	[SerializeField]
	private IntOptionHandler shadowOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x78")]
	[Cpp2IlInjected.Token(Token = "0x4002582")]
	[SerializeField]
	private BoolOptionHandler ambientOcclusionOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x80")]
	[Cpp2IlInjected.Token(Token = "0x4002583")]
	[SerializeField]
	private IntOptionHandler screenSpaceReflectionsOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x88")]
	[Cpp2IlInjected.Token(Token = "0x4002584")]
	[SerializeField]
	private BoolOptionHandler grainOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x90")]
	[Cpp2IlInjected.Token(Token = "0x4002585")]
	[SerializeField]
	private BoolOptionHandler depthOfFieldOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x98")]
	[Cpp2IlInjected.Token(Token = "0x4002586")]
	[SerializeField]
	private BoolOptionHandler bloomOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA0")]
	[Cpp2IlInjected.Token(Token = "0x4002587")]
	[SerializeField]
	private BoolOptionHandler chromaticAbberationOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0xA8")]
	[Cpp2IlInjected.Token(Token = "0x4002588")]
	[SerializeField]
	private BoolOptionHandler vignetteOptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB0")]
	[Cpp2IlInjected.Token(Token = "0x4002589")]
	private List<Vector2Int> screenResolutionLookup;

	[Cpp2IlInjected.FieldOffset(Offset = "0xB8")]
	[Cpp2IlInjected.Token(Token = "0x400258A")]
	private GraphicsManager.SavedSettings customisedSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC0")]
	[Cpp2IlInjected.Token(Token = "0x400258B")]
	private bool _blockUpdateSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0xC1")]
	[Cpp2IlInjected.Token(Token = "0x400258C")]
	private bool allowSettingToCustom;

	[Cpp2IlInjected.Token(Token = "0x6002CA4")]
	[Cpp2IlInjected.Address(RVA = "0x66D1F0", Offset = "0x66C1F0", VA = "0x18066D1F0")]
	private void InitResolutionDictionaries()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CA5")]
	[Cpp2IlInjected.Address(RVA = "0x66D440", Offset = "0x66C440", VA = "0x18066D440")]
	private void UpdateResolutionUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CA6")]
	[Cpp2IlInjected.Address(RVA = "0x66D890", Offset = "0x66C890", VA = "0x18066D890")]
	private int LookupResolutionCodes(int width, int height)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6002CA7")]
	[Cpp2IlInjected.Address(RVA = "0x66D9A0", Offset = "0x66C9A0", VA = "0x18066D9A0")]
	public void Initialise()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CA8")]
	[Cpp2IlInjected.Address(RVA = "0x66DB30", Offset = "0x66CB30", VA = "0x18066DB30")]
	private void RedrawUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CA9")]
	[Cpp2IlInjected.Address(RVA = "0x66DD40", Offset = "0x66CD40", VA = "0x18066DD40")]
	public void UpdateFullscreenSetting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CAA")]
	[Cpp2IlInjected.Address(RVA = "0x66DD90", Offset = "0x66CD90", VA = "0x18066DD90")]
	public void UpdateResolutionSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CAB")]
	[Cpp2IlInjected.Address(RVA = "0x66DE80", Offset = "0x66CE80", VA = "0x18066DE80")]
	public void UpdateQualitySetting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CAC")]
	[Cpp2IlInjected.Address(RVA = "0x66DFD0", Offset = "0x66CFD0", VA = "0x18066DFD0")]
	public void UpdateSetting()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CAD")]
	[Cpp2IlInjected.Address(RVA = "0x66E2E0", Offset = "0x66D2E0", VA = "0x18066E2E0")]
	private void CheckQualityPreset()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CAE")]
	[Cpp2IlInjected.Address(RVA = "0x66E460", Offset = "0x66D460", VA = "0x18066E460", Slot = "6")]
	public override void RejectSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CAF")]
	[Cpp2IlInjected.Address(RVA = "0x66E460", Offset = "0x66D460", VA = "0x18066E460", Slot = "4")]
	public override void SetupSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CB0")]
	[Cpp2IlInjected.Address(RVA = "0x66E470", Offset = "0x66D470", VA = "0x18066E470", Slot = "5")]
	public override void ApplySettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002CB1")]
	[Cpp2IlInjected.Address(RVA = "0x66E4E0", Offset = "0x66D4E0", VA = "0x18066E4E0", Slot = "7")]
	public override bool HaveSettingsChanged()
	{
		return default(bool);
	}

	[Cpp2IlInjected.Token(Token = "0x6002CB2")]
	[Cpp2IlInjected.Address(RVA = "0x66E680", Offset = "0x66D680", VA = "0x18066E680")]
	public GraphicsApplicator()
	{
	}
}
