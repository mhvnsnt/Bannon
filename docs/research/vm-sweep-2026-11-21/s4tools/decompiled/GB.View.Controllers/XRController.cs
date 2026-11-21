using System;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.View.Controllers;

[Cpp2IlInjected.Token(Token = "0x2000778")]
public class XRController : ViewController
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002620")]
	public bool ForceBlockVRGUIInput;

	[Cpp2IlInjected.Token(Token = "0x4002621")]
	public static Action OnRigCreated;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4002622")]
	[SerializeField]
	private float CameraNearClipOverride;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002623")]
	private float platformForwardOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4002624")]
	private GameObject _CameraObject;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4002625")]
	private Transform _centreTransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x68")]
	[Cpp2IlInjected.Token(Token = "0x4002626")]
	private Camera _currentCamera;

	[Cpp2IlInjected.FieldOffset(Offset = "0x70")]
	[Cpp2IlInjected.Token(Token = "0x4002627")]
	public float BlinkTime;

	[Cpp2IlInjected.FieldOffset(Offset = "0x74")]
	[Cpp2IlInjected.Token(Token = "0x4002628")]
	private bool _changingPoint;

	[Cpp2IlInjected.FieldOffset(Offset = "0x75")]
	[Cpp2IlInjected.Token(Token = "0x4002629")]
	private bool _gameStarted;

	[Cpp2IlInjected.Token(Token = "0x6002D95")]
	[Cpp2IlInjected.Address(RVA = "0x67FEE0", Offset = "0x67EEE0", VA = "0x18067FEE0")]
	[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.SubsystemRegistration)]
	private static void ResetStatics()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D96")]
	[Cpp2IlInjected.Address(RVA = "0x67FF20", Offset = "0x67EF20", VA = "0x18067FF20")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D97")]
	[Cpp2IlInjected.Address(RVA = "0x6800F0", Offset = "0x67F0F0", VA = "0x1806800F0")]
	private void RegenerateCamera(Scene arg0, Scene arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D98")]
	[Cpp2IlInjected.Address(RVA = "0x680100", Offset = "0x67F100", VA = "0x180680100")]
	private void ReplaceCamera()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D99")]
	[Cpp2IlInjected.Address(RVA = "0x6804F0", Offset = "0x67F4F0", VA = "0x1806804F0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D9A")]
	[Cpp2IlInjected.Address(RVA = "0x680640", Offset = "0x67F640", VA = "0x180680640")]
	private void MovementAllow()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D9B")]
	[Cpp2IlInjected.Address(RVA = "0x680650", Offset = "0x67F650", VA = "0x180680650")]
	private void MovementBlock()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D9C")]
	[Cpp2IlInjected.Address(RVA = "0x680660", Offset = "0x67F660", VA = "0x180680660")]
	public void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D9D")]
	[Cpp2IlInjected.Address(RVA = "0x680670", Offset = "0x67F670", VA = "0x180680670", Slot = "4")]
	public override Vector3 GetForward()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D9E")]
	[Cpp2IlInjected.Address(RVA = "0x6806B0", Offset = "0x67F6B0", VA = "0x1806806B0", Slot = "5")]
	public override Vector3 GetUIPosition(float forwardMultiplier)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D9F")]
	[Cpp2IlInjected.Address(RVA = "0x6807E0", Offset = "0x67F7E0", VA = "0x1806807E0", Slot = "6")]
	public override Quaternion GetUIRotation()
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA0")]
	[Cpp2IlInjected.Address(RVA = "0x680860", Offset = "0x67F860", VA = "0x180680860", Slot = "7")]
	protected override void AddEffects()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA1")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	protected override void AddGraphicalElement()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA2")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	protected override void SetGraphicsLimiters()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA3")]
	[Cpp2IlInjected.Address(RVA = "0x680660", Offset = "0x67F660", VA = "0x180680660")]
	private void UpdateVR()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA4")]
	[Cpp2IlInjected.Address(RVA = "0x680B90", Offset = "0x67FB90", VA = "0x180680B90")]
	private void UpdateVRPosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA5")]
	[Cpp2IlInjected.Address(RVA = "0x6810E0", Offset = "0x6800E0", VA = "0x1806810E0")]
	private void SetCameraEyeInfo(Camera eye, Camera camera)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA6")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void UpdateAnchor()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA7")]
	[Cpp2IlInjected.Address(RVA = "0x6813D0", Offset = "0x6803D0", VA = "0x1806813D0")]
	public void MoveToNext()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA8")]
	[Cpp2IlInjected.Address(RVA = "0x681440", Offset = "0x680440", VA = "0x180681440")]
	public void MoveToPrev()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DA9")]
	[Cpp2IlInjected.Address(RVA = "0x6814B0", Offset = "0x6804B0", VA = "0x1806814B0", Slot = "10")]
	public override void DoChange(Action move)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DAA")]
	[Cpp2IlInjected.Address(RVA = "0x681680", Offset = "0x680680", VA = "0x180681680", Slot = "11")]
	public override void CompleteChange()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DAB")]
	[Cpp2IlInjected.Address(RVA = "0x681890", Offset = "0x680890", VA = "0x180681890")]
	public void FinishedMove()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DAC")]
	[Cpp2IlInjected.Address(RVA = "0x6818A0", Offset = "0x6808A0", VA = "0x1806818A0")]
	public XRController()
	{
	}
}
