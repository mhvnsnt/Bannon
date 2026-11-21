using Cinemachine;
using Cpp2IlInjected;
using UnityEditor.PostProcessing;
using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

[Cpp2IlInjected.Token(Token = "0x20001C0")]
public class URPSettingsApplicator : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4000776")]
	public ScriptableRendererFeature m_SSAORenderFeature;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4000777")]
	public ScreenSpaceReflections m_SSRRenderFeature;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x4000778")]
	private VolumeProfile profile;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x4000779")]
	private UnityEditor.PostProcessing.GraphicsSettings m_GraphicsSettings;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400077A")]
	private UniversalAdditionalCameraData m_CameraData;

	[Cpp2IlInjected.Token(Token = "0x170000D9")]
	public UnityEditor.PostProcessing.GraphicsSettings GraphicsSettings
	{
		[Cpp2IlInjected.Token(Token = "0x600090F")]
		[Cpp2IlInjected.Address(RVA = "0x5777F0", Offset = "0x5767F0", VA = "0x1805777F0")]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6000910")]
		[Cpp2IlInjected.Address(RVA = "0x7449E0", Offset = "0x7439E0", VA = "0x1807449E0")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6000911")]
	[Cpp2IlInjected.Address(RVA = "0x744B60", Offset = "0x743B60", VA = "0x180744B60")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000912")]
	[Cpp2IlInjected.Address(RVA = "0x744BF0", Offset = "0x743BF0", VA = "0x180744BF0")]
	public void OnCameraCut(CinemachineBrain cinemachineBrain)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000913")]
	[Cpp2IlInjected.Address(RVA = "0x744C70", Offset = "0x743C70", VA = "0x180744C70")]
	public void ApplyCameraSettings(UnityEditor.PostProcessing.GraphicsSettings newSettings)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000914")]
	[Cpp2IlInjected.Address(RVA = "0x744E30", Offset = "0x743E30", VA = "0x180744E30")]
	private void ApplyCameraSettings()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000915")]
	[Cpp2IlInjected.Address(RVA = "0x744ED0", Offset = "0x743ED0", VA = "0x180744ED0")]
	private void ApplyPostProcessing(GameObject targetCamera)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000916")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	public URPSettingsApplicator()
	{
	}
}
