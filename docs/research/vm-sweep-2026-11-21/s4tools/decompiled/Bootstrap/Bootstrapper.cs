using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace Bootstrap;

[Cpp2IlInjected.Token(Token = "0x2000328")]
public abstract class Bootstrapper : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400115B")]
	public bool BootstrapOnSceneChange;

	[Cpp2IlInjected.Token(Token = "0x600100D")]
	[Cpp2IlInjected.Address(RVA = "0x375A30", Offset = "0x374A30", VA = "0x180375A30")]
	public void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600100E")]
	[Cpp2IlInjected.Address(RVA = "0x41D050", Offset = "0x41C050", VA = "0x18041D050")]
	private void OnEnable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600100F")]
	[Cpp2IlInjected.Address(RVA = "0x41D120", Offset = "0x41C120", VA = "0x18041D120")]
	private void OnDisable()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001010")]
	[Cpp2IlInjected.Address(RVA = "0x41D1C0", Offset = "0x41C1C0", VA = "0x18041D1C0")]
	public void SceneManager_sceneLoaded(Scene arg0, LoadSceneMode arg1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001011")]
	[Cpp2IlInjected.Address(Slot = "4")]
	protected abstract void Bootstrap();

	[Cpp2IlInjected.Token(Token = "0x6001012")]
	[Cpp2IlInjected.Address(RVA = "0xB35880", Offset = "0xB34880", VA = "0x180B35880")]
	protected T Bootstrap<T>(GameObject go, bool reverse = false) where T : MonoBehaviour
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x6001013")]
	[Cpp2IlInjected.Address(RVA = "0xB359F0", Offset = "0xB349F0", VA = "0x180B359F0")]
	private void Unbootstrap<T>(GameObject go) where T : MonoBehaviour
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001014")]
	[Cpp2IlInjected.Address(RVA = "0x368500", Offset = "0x367500", VA = "0x180368500")]
	protected Bootstrapper()
	{
	}
}
