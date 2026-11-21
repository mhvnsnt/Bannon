using Cpp2IlInjected;
using UnityEngine;

namespace GB.View.Controllers;

[Cpp2IlInjected.Token(Token = "0x2000774")]
public class PSVRViewController : ViewController
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4002612")]
	public bool ForceBlockVRGUIInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4002613")]
	private float platformForwardOffset;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4002614")]
	private GameObject _CameraObject;

	[Cpp2IlInjected.Token(Token = "0x4002615")]
	private static string CameraPrefabPath;

	[Cpp2IlInjected.Token(Token = "0x6002D73")]
	[Cpp2IlInjected.Address(RVA = "0x67DF80", Offset = "0x67CF80", VA = "0x18067DF80")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D74")]
	[Cpp2IlInjected.Address(RVA = "0x67E6C0", Offset = "0x67D6C0", VA = "0x18067E6C0")]
	public void LateUpdate()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D75")]
	[Cpp2IlInjected.Address(RVA = "0x67E6D0", Offset = "0x67D6D0", VA = "0x18067E6D0", Slot = "4")]
	public override Vector3 GetForward()
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D76")]
	[Cpp2IlInjected.Address(RVA = "0x67E760", Offset = "0x67D760", VA = "0x18067E760", Slot = "5")]
	public override Vector3 GetUIPosition(float forwardMultiplier)
	{
		return default(Vector3);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D77")]
	[Cpp2IlInjected.Address(RVA = "0x67E930", Offset = "0x67D930", VA = "0x18067E930", Slot = "6")]
	public override Quaternion GetUIRotation()
	{
		return default(Quaternion);
	}

	[Cpp2IlInjected.Token(Token = "0x6002D78")]
	[Cpp2IlInjected.Address(RVA = "0x67EA00", Offset = "0x67DA00", VA = "0x18067EA00", Slot = "7")]
	protected override void AddEffects()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D79")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "8")]
	protected override void AddGraphicalElement()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D7A")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40", Slot = "9")]
	protected override void SetGraphicsLimiters()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D7B")]
	[Cpp2IlInjected.Address(RVA = "0x67EAE0", Offset = "0x67DAE0", VA = "0x18067EAE0")]
	private void UpdateVR()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D7C")]
	[Cpp2IlInjected.Address(RVA = "0x67F140", Offset = "0x67E140", VA = "0x18067F140")]
	private void UpdateVRPosition()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002D7D")]
	[Cpp2IlInjected.Address(RVA = "0x67F870", Offset = "0x67E870", VA = "0x18067F870")]
	public PSVRViewController()
	{
	}
}
