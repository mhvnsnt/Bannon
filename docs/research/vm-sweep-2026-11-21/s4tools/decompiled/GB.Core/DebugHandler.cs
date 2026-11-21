using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace GB.Core;

[Cpp2IlInjected.Token(Token = "0x2000783")]
public class DebugHandler : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4002668")]
	private bool showDebugMenu;

	[Cpp2IlInjected.FieldOffset(Offset = "0x1C")]
	[Cpp2IlInjected.Token(Token = "0x4002669")]
	private float cachedSceneChangeTime;

	[Cpp2IlInjected.Token(Token = "0x6002DF5")]
	[Cpp2IlInjected.Address(RVA = "0x687A60", Offset = "0x686A60", VA = "0x180687A60")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DF6")]
	[Cpp2IlInjected.Address(RVA = "0x687B30", Offset = "0x686B30", VA = "0x180687B30")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DF7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	private void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DF8")]
	[Cpp2IlInjected.Address(RVA = "0x687BD0", Offset = "0x686BD0", VA = "0x180687BD0")]
	private void OnGUI()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DF9")]
	[Cpp2IlInjected.Address(RVA = "0x688100", Offset = "0x687100", VA = "0x180688100")]
	private void OnSceneChange(Scene prev, Scene next)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DFA")]
	[Cpp2IlInjected.Address(RVA = "0x688160", Offset = "0x687160", VA = "0x180688160")]
	public void EnableDebugView()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DFB")]
	[Cpp2IlInjected.Address(RVA = "0x6882B0", Offset = "0x6872B0", VA = "0x1806882B0")]
	public void DisableDebugView()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DFC")]
	[Cpp2IlInjected.Address(RVA = "0x688400", Offset = "0x687400", VA = "0x180688400")]
	public void TakeDebugScreenshot()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002DFD")]
	[Cpp2IlInjected.Address(RVA = "0x6885E0", Offset = "0x6875E0", VA = "0x1806885E0")]
	public DebugHandler()
	{
	}
}
