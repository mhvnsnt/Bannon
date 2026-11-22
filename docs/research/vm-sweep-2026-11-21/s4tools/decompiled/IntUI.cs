using System.Runtime.CompilerServices;
using System.Runtime.InteropServices;
using Cpp2IlInjected;
using GB.Gamemodes;
using UnityEngine.EventSystems;
using UnityEngine.UI;

[Cpp2IlInjected.Token(Token = "0x2000138")]
public class IntUI : MonoModeOption<int>, ISubmitHandler, IEventSystemHandler, IPointerClickHandler, IMoveHandler
{
	[Cpp2IlInjected.Token(Token = "0x2000139")]
	public delegate void OptionChanged(int intValue);

	[Cpp2IlInjected.FieldOffset(Offset = "0x18")]
	[Cpp2IlInjected.Token(Token = "0x40004DC")]
	public string Title;

	[Cpp2IlInjected.FieldOffset(Offset = "0x20")]
	[Cpp2IlInjected.Token(Token = "0x40004DD")]
	public bool UseMinMax;

	[Cpp2IlInjected.FieldOffset(Offset = "0x24")]
	[Cpp2IlInjected.Token(Token = "0x40004DE")]
	public int MinValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x28")]
	[Cpp2IlInjected.Token(Token = "0x40004DF")]
	public int MaxValue;

	[Cpp2IlInjected.FieldOffset(Offset = "0x2C")]
	[Cpp2IlInjected.Token(Token = "0x40004E0")]
	public int IncrementAmount;

	[Cpp2IlInjected.FieldOffset(Offset = "0x30")]
	[Cpp2IlInjected.Token(Token = "0x40004E1")]
	public MoveDirection IncreaseDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x34")]
	[Cpp2IlInjected.Token(Token = "0x40004E2")]
	public MoveDirection DecreaseDirection;

	[Cpp2IlInjected.FieldOffset(Offset = "0x38")]
	[Cpp2IlInjected.Token(Token = "0x40004E3")]
	public Button ThisButton;

	[Cpp2IlInjected.FieldOffset(Offset = "0x40")]
	[Cpp2IlInjected.Token(Token = "0x40004E4")]
	public Text TitleText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x40004E5")]
	public Text IntText;

	[Cpp2IlInjected.FieldOffset(Offset = "0x58")]
	[Cpp2IlInjected.Token(Token = "0x40004E7")]
	private int _currentValue;

	[Cpp2IlInjected.Token(Token = "0x17000099")]
	public int CurrentValue
	{
		[Cpp2IlInjected.Token(Token = "0x6000659")]
		[Cpp2IlInjected.Address(RVA = "0x56D870", Offset = "0x56C870", VA = "0x18056D870")]
		get
		{
			return default(int);
		}
		[Cpp2IlInjected.Token(Token = "0x600065A")]
		[Cpp2IlInjected.Address(RVA = "0x6AD370", Offset = "0x6AC370", VA = "0x1806AD370")]
		set
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1400000E")]
	public event OptionChanged OnChange
	{
		[Cpp2IlInjected.Token(Token = "0x6000657")]
		[Cpp2IlInjected.Address(RVA = "0x6AD250", Offset = "0x6AC250", VA = "0x1806AD250")]
		[CompilerGenerated]
		add
		{
		}
		[Cpp2IlInjected.Token(Token = "0x6000658")]
		[Cpp2IlInjected.Address(RVA = "0x6AD2E0", Offset = "0x6AC2E0", VA = "0x1806AD2E0")]
		[CompilerGenerated]
		remove
		{
		}
	}

	[Cpp2IlInjected.Token(Token = "0x600065B")]
	[Cpp2IlInjected.Address(RVA = "0x386A00", Offset = "0x385A00", VA = "0x180386A00", Slot = "4")]
	public override string GetOptionName()
	{
		return null;
	}

	[Cpp2IlInjected.Token(Token = "0x600065C")]
	[Cpp2IlInjected.Address(RVA = "0x56D870", Offset = "0x56C870", VA = "0x18056D870", Slot = "5")]
	public override int GetOptionValue()
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x600065D")]
	[Cpp2IlInjected.Address(RVA = "0x6AD400", Offset = "0x6AC400", VA = "0x1806AD400", Slot = "6")]
	public void OnSubmit(BaseEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600065E")]
	[Cpp2IlInjected.Address(RVA = "0x6AD410", Offset = "0x6AC410", VA = "0x1806AD410", Slot = "7")]
	public void OnPointerClick(PointerEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x600065F")]
	[Cpp2IlInjected.Address(RVA = "0x6AD460", Offset = "0x6AC460", VA = "0x1806AD460", Slot = "8")]
	public void OnMove(AxisEventData eventData)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000660")]
	[Cpp2IlInjected.Address(RVA = "0x6AD4C0", Offset = "0x6AC4C0", VA = "0x1806AD4C0")]
	public void Activate([Optional] string title, int currentValue = 0, bool useMinMax = false, int minValue = 0, int maxValue = 0, int incrementOverride = 1)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000661")]
	[Cpp2IlInjected.Address(RVA = "0x6AD570", Offset = "0x6AC570", VA = "0x1806AD570")]
	public void SetInt(int value)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000662")]
	[Cpp2IlInjected.Address(RVA = "0x6AD400", Offset = "0x6AC400", VA = "0x1806AD400")]
	public void IncreaseInt()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000663")]
	[Cpp2IlInjected.Address(RVA = "0x6AD5D0", Offset = "0x6AC5D0", VA = "0x1806AD5D0")]
	public void DecreaseInt()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000664")]
	[Cpp2IlInjected.Address(RVA = "0x6AD5E0", Offset = "0x6AC5E0", VA = "0x1806AD5E0")]
	private void SetIntText()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000665")]
	[Cpp2IlInjected.Address(RVA = "0x6AD620", Offset = "0x6AC620", VA = "0x1806AD620")]
	private void SendEvents()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6000666")]
	[Cpp2IlInjected.Address(RVA = "0x6AD640", Offset = "0x6AC640", VA = "0x1806AD640")]
	private int MinMaxValue(int value)
	{
		return default(int);
	}

	[Cpp2IlInjected.Token(Token = "0x6000667")]
	[Cpp2IlInjected.Address(RVA = "0x6AD660", Offset = "0x6AC660", VA = "0x1806AD660")]
	public IntUI()
	{
	}
}
