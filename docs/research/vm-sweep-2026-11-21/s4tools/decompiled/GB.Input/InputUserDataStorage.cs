using System.Runtime.InteropServices;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.InputSystem;
using UnityEngine.InputSystem.Users;

namespace GB.Input;

[Cpp2IlInjected.Token(Token = "0x20005ED")]
public class InputUserDataStorage : MonoBehaviour
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x4001EA5")]
	public string playerPrefsBaseKey;

	[Cpp2IlInjected.Token(Token = "0x4001EA6")]
	private const string InputVersionKey = "InputVersion";

	[Cpp2IlInjected.Token(Token = "0x4001EA7")]
	private const string kInputFilename = "Input.txt";

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x4001EA8")]
	public KeyValueFileIO inputData;

	[Cpp2IlInjected.Token(Token = "0x6002398")]
	[Cpp2IlInjected.Address(RVA = "0x5C6500", Offset = "0x5C5500", VA = "0x1805C6500")]
	private void Awake()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6002399")]
	[Cpp2IlInjected.Address(RVA = "0x5C65F0", Offset = "0x5C55F0", VA = "0x1805C65F0")]
	private void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600239A")]
	[Cpp2IlInjected.Address(RVA = "0x5C67C0", Offset = "0x5C57C0", VA = "0x1805C67C0")]
	private void OnDestroy()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600239B")]
	[Cpp2IlInjected.Address(RVA = "0x5C69E0", Offset = "0x5C59E0", VA = "0x1805C69E0")]
	private void LoadPref()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600239C")]
	[Cpp2IlInjected.Address(RVA = "0x5C6CF0", Offset = "0x5C5CF0", VA = "0x1805C6CF0")]
	public void ResetAllInputs(bool save = true)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600239D")]
	[Cpp2IlInjected.Address(RVA = "0x5C6EA0", Offset = "0x5C5EA0", VA = "0x1805C6EA0")]
	public void ResetPlayer(int playerID)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600239E")]
	[Cpp2IlInjected.Address(RVA = "0x5C6FD0", Offset = "0x5C5FD0", VA = "0x1805C6FD0")]
	public void SaveInputData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600239F")]
	[Cpp2IlInjected.Address(RVA = "0x5C7080", Offset = "0x5C6080", VA = "0x1805C7080")]
	public void PrepSaveInputData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A0")]
	[Cpp2IlInjected.Address(RVA = "0x5C7160", Offset = "0x5C6160", VA = "0x1805C7160")]
	public void ReadInputPlayerPrefs()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A1")]
	[Cpp2IlInjected.Address(RVA = "0x5C7370", Offset = "0x5C6370", VA = "0x1805C7370")]
	private void OnControllerConnected([In] InputDevice device, int userIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A2")]
	[Cpp2IlInjected.Address(RVA = "0x5C73F0", Offset = "0x5C63F0", VA = "0x1805C73F0")]
	private void OnNewControllerUser([In] InputUser user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A3")]
	[Cpp2IlInjected.Address(RVA = "0x5C7400", Offset = "0x5C6400", VA = "0x1805C7400")]
	public void UpdateVibration(bool feedback)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A4")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public void UpdateMapLayout()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A5")]
	[Cpp2IlInjected.Address(RVA = "0x5C7660", Offset = "0x5C6660", VA = "0x1805C7660")]
	private void LoadBinding([In] InputUser user)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A6")]
	[Cpp2IlInjected.Address(RVA = "0x5C7900", Offset = "0x5C6900", VA = "0x1805C7900")]
	public void SaveAll(bool saveNow = false)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A7")]
	[Cpp2IlInjected.Address(RVA = "0x5C79E0", Offset = "0x5C69E0", VA = "0x1805C79E0")]
	private void SaveAllBindings(bool saveNow)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A8")]
	[Cpp2IlInjected.Address(RVA = "0x5C7AB0", Offset = "0x5C6AB0", VA = "0x1805C7AB0")]
	public void SaveBindings(int userIndex, bool saveNow)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023A9")]
	[Cpp2IlInjected.Address(RVA = "0x5C7B30", Offset = "0x5C6B30", VA = "0x1805C7B30")]
	private void SaveBindings([In] InputUser user, bool saveNow)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x60023AA")]
	[Cpp2IlInjected.Address(RVA = "0x5C7C70", Offset = "0x5C6C70", VA = "0x1805C7C70")]
	private string GetBasePlayerPrefsKey()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60023AB")]
	[Cpp2IlInjected.Address(RVA = "0x5C7CB0", Offset = "0x5C6CB0", VA = "0x1805C7CB0")]
	private string GetInputUserBindingsPlayerPrefsKey([In] InputUser user)
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x60023AC")]
	[Cpp2IlInjected.Address(RVA = "0x5C7F10", Offset = "0x5C6F10", VA = "0x1805C7F10")]
	public InputUserDataStorage()
	{
	}
}
