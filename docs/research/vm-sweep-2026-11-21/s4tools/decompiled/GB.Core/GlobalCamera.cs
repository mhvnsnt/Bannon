using System;
using System.Collections.Generic;
using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.Core;

[Cpp2IlInjected.Token(Token = "0x200077F")]
public class GlobalCamera : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x4002646")]
	public static readonly Vector3 HardCodedMenuCameraPosition;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002647")]
	public LayerMask MenuCullMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002648")]
	public LayerMask NonMenuCullMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4002649")]
	public LayerMask VRCullMask;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400264A")]
	public Camera CameraRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400264B")]
	public CMOffsets CameraScriptRef;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400264C")]
	public bool UseClearColourOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x3C")]
	[Cpp2IlInjected.Token(Token = "0x400264D")]
	public Color ClearColourOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x400264E")]
	private bool _prepAlertHotLoad;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400264F")]
	[SerializeField]
	private KawaseBlur _camBlur;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002650")]
	private AnimFloat blurAnim;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002651")]
	private GlobalCameraMarker _activeMarker;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002652")]
	private List<GlobalCameraMarker> _activeMarkers;

	[Cpp2IlInjected.Token(Token = "0x17000494")]
	public ForceBeastTarget targetOverride
	{
		[Cpp2IlInjected.Token(Token = "0x6002DCA")]
		[Cpp2IlInjected.Address(RVA = "0x517F10", Offset = "0x516F10", VA = "0x180517F10")]
		[CompilerGenerated]
		get
		{
			return null;
		}
		[Cpp2IlInjected.Token(Token = "0x6002DCB")]
		[Cpp2IlInjected.Address(RVA = "0x683610", Offset = "0x682610", VA = "0x180683610")]
		[CompilerGenerated]
		private set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000495")]
	public bool BlurEnabled
	{
		[Cpp2IlInjected.Token(Token = "0x6002DD9")]
		[Cpp2IlInjected.Address(RVA = "0x684F90", Offset = "0x683F90", VA = "0x180684F90")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000496")]
	public float BlurAmount
	{
		[Cpp2IlInjected.Token(Token = "0x6002DDA")]
		[Cpp2IlInjected.Address(RVA = "0x6850B0", Offset = "0x6840B0", VA = "0x1806850B0")]
		get
		{
			return default(float);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6002DCC")]
	[Cpp2IlInjected.Address(RVA = "0x683620", Offset = "0x682620", VA = "0x180683620")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DCD")]
	[Cpp2IlInjected.Address(RVA = "0x683B70", Offset = "0x682B70", VA = "0x180683B70")]
	private void OnNewActiveCamera(Camera newCamera)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DCE")]
	[Cpp2IlInjected.Address(RVA = "0x683CD0", Offset = "0x682CD0", VA = "0x180683CD0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DCF")]
	[Cpp2IlInjected.Address(RVA = "0x683DD0", Offset = "0x682DD0", VA = "0x180683DD0")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DD0")]
	[Cpp2IlInjected.Address(RVA = "0x683F70", Offset = "0x682F70", VA = "0x180683F70")]
	public void SetBlur(float value, float duration, float delay = 0f, [Optional] Action onComplete)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DD1")]
	[Cpp2IlInjected.Address(RVA = "0x684210", Offset = "0x683210", VA = "0x180684210")]
	private void DisableBlur()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DD2")]
	[Cpp2IlInjected.Address(RVA = "0x684280", Offset = "0x683280", VA = "0x180684280")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DD3")]
	[Cpp2IlInjected.Address(RVA = "0x684370", Offset = "0x683370", VA = "0x180684370")]
	private void OnLoadScreenDismiss()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DD4")]
	[Cpp2IlInjected.Address(RVA = "0x6844A0", Offset = "0x6834A0", VA = "0x1806844A0")]
	private void OnSceneChanged(Scene previous, Scene next)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DD5")]
	[Cpp2IlInjected.Address(RVA = "0x684CC0", Offset = "0x683CC0", VA = "0x180684CC0")]
	public void OverrideCameraTarget(GameObject obj, Vector3 targetAngle, float targetDistance)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DD6")]
	[Cpp2IlInjected.Address(RVA = "0x684D00", Offset = "0x683D00", VA = "0x180684D00")]
	public void EnableTargetOverride()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DD7")]
	[Cpp2IlInjected.Address(RVA = "0x684E40", Offset = "0x683E40", VA = "0x180684E40")]
	public void DisableTargetOverride()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DD8")]
	[Cpp2IlInjected.Address(RVA = "0x684F80", Offset = "0x683F80", VA = "0x180684F80")]
	public void PrepAlertHotLoad()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DDB")]
	[Cpp2IlInjected.Address(RVA = "0x6851D0", Offset = "0x6841D0", VA = "0x1806851D0")]
	public void AddMarkers(GlobalCameraMarker markers)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DDC")]
	[Cpp2IlInjected.Address(RVA = "0x6853B0", Offset = "0x6843B0", VA = "0x1806853B0")]
	public void RemoveMarkers(GlobalCameraMarker markers)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DDD")]
	[Cpp2IlInjected.Address(RVA = "0x685630", Offset = "0x684630", VA = "0x180685630")]
	public void SetActiveMarkers(GlobalCameraMarker markers)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DDE")]
	[Cpp2IlInjected.Address(RVA = "0x685A10", Offset = "0x684A10", VA = "0x180685A10")]
	public GlobalCamera()
	{
	}
}
