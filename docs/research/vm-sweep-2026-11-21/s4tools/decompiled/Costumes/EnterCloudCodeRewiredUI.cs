using System.Collections.Generic;
using Cpp2IlInjected;
using UnityEngine;
using UnityEngine.InputSystem.Users;

namespace Costumes;

[Cpp2IlInjected.Token(Token = "0x20004AE")]
public class EnterCloudCodeRewiredUI : MonoBehaviour
{
	[Cpp2IlInjected.Token(Token = "0x20004AF")]
	public delegate void CodeReturnedDelegate(string code);

	[Cpp2IlInjected.Token(Token = "0x20004B0")]
	public delegate void CodeCancelledDelegate();

	[Cpp2IlInjected.Token(Token = "0x4001889")]
	private const float INPUT_THRESHOLD = 0.5f;

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x400188A")]
	public RectTransform CodeUITransform;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x400188B")]
	public RectTransform CodeNumbersContainerPanel;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x400188C")]
	public CloudCodeRewiredNumber CodeNumberTemplate;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x400188D")]
	private List<CloudCodeRewiredNumber> _codeNumbers;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x400188E")]
	private int _currentNumberIndex;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x400188F")]
	private readonly Vector3[] _joinSlotCanvasPositions;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x4001890")]
	private InputUser _playerInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x4C")]
	[Cpp2IlInjected.Token(Token = "0x4001891")]
	private int _prevHorizontalInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x4001892")]
	private int _prevVerticalInput;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x4001893")]
	private CodeReturnedDelegate _codeReturned;

	[Cpp2IlInjected.FieldOffset(Offset = "0x60")]
	[Cpp2IlInjected.Token(Token = "0x4001894")]
	private CodeCancelledDelegate _codeCancelled;

	[Cpp2IlInjected.Token(Token = "0x17000229")]
	private CloudCodeRewiredNumber CurrentNumber
	{
		[Cpp2IlInjected.Token(Token = "0x6001A42")]
		[Cpp2IlInjected.Address(RVA = "0x4E5A50", Offset = "0x4E4A50", VA = "0x1804E5A50")]
		get
		{
			return null;
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001A43")]
	[Cpp2IlInjected.Address(RVA = "0x4E5AC0", Offset = "0x4E4AC0", VA = "0x1804E5AC0")]
	public void Activate(int slot, InputUser playerInput, CodeReturnedDelegate codeReturned, CodeCancelledDelegate codeEntryCancelled)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A44")]
	[Cpp2IlInjected.Address(RVA = "0x4E5C30", Offset = "0x4E4C30", VA = "0x1804E5C30")]
	public void Start()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A45")]
	[Cpp2IlInjected.Address(RVA = "0x4E5F30", Offset = "0x4E4F30", VA = "0x1804E5F30")]
	public void Update()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A46")]
	[Cpp2IlInjected.Address(RVA = "0x4E6230", Offset = "0x4E5230", VA = "0x1804E6230")]
	private void SelectNumber(int numIndex)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A47")]
	[Cpp2IlInjected.Address(RVA = "0x4E63A0", Offset = "0x4E53A0", VA = "0x1804E63A0")]
	private void ReturnCode()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A48")]
	[Cpp2IlInjected.Address(RVA = "0x4E6840", Offset = "0x4E5840", VA = "0x1804E6840")]
	private void CancelCodeEntry()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001A49")]
	[Cpp2IlInjected.Address(RVA = "0x4E6960", Offset = "0x4E5960", VA = "0x1804E6960")]
	public EnterCloudCodeRewiredUI()
	{
	}
}
