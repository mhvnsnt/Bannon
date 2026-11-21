using CS.CorePlatform.Base.Client.Part;
using Coatsink.Platform.Systems.Storage;
using Cpp2IlInjected;

namespace CS.CorePlatform.CSPlatform;

[Cpp2IlInjected.Token(Token = "0x20004EB")]
public class CSLoadCarrier : BaseStorage
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x48")]
	[Cpp2IlInjected.Token(Token = "0x400198A")]
	private bool _saving;

	[Cpp2IlInjected.FieldOffset(Offset = "0x49")]
	[Cpp2IlInjected.Token(Token = "0x400198B")]
	private bool _loading;

	[Cpp2IlInjected.FieldOffset(Offset = "0x50")]
	[Cpp2IlInjected.Token(Token = "0x400198C")]
	private MultiStorageTask storageTask;

	[Cpp2IlInjected.Token(Token = "0x17000248")]
	public override bool IsBusy
	{
		[Cpp2IlInjected.Token(Token = "0x6001BC2")]
		[Cpp2IlInjected.Address(RVA = "0x508C10", Offset = "0x507C10", VA = "0x180508C10", Slot = "4")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x17000249")]
	public override bool IsLoading
	{
		[Cpp2IlInjected.Token(Token = "0x6001BC3")]
		[Cpp2IlInjected.Address(RVA = "0x508C20", Offset = "0x507C20", VA = "0x180508C20", Slot = "7")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x1700024A")]
	public override bool IsSaving
	{
		[Cpp2IlInjected.Token(Token = "0x6001BC4")]
		[Cpp2IlInjected.Address(RVA = "0x508C30", Offset = "0x507C30", VA = "0x180508C30", Slot = "8")]
		get
		{
			return default(bool);
		}
	}

	[Cpp2IlInjected.Token(Token = "0x6001BC5")]
	[Cpp2IlInjected.Address(RVA = "0x508C40", Offset = "0x507C40", VA = "0x180508C40", Slot = "10")]
	protected override void LoadData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BC6")]
	[Cpp2IlInjected.Address(RVA = "0x509000", Offset = "0x508000", VA = "0x180509000", Slot = "9")]
	protected override void SaveData()
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BC7")]
	[Cpp2IlInjected.Address(RVA = "0x509530", Offset = "0x508530", VA = "0x180509530")]
	private void SaveComplete(MultiStorageTask obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BC8")]
	[Cpp2IlInjected.Address(RVA = "0x509560", Offset = "0x508560", VA = "0x180509560")]
	private void LoadComplete(MultiStorageTask obj)
	{
	}

	[Cpp2IlInjected.Token(Token = "0x6001BC9")]
	[Cpp2IlInjected.Address(RVA = "0x509710", Offset = "0x508710", VA = "0x180509710")]
	public CSLoadCarrier()
	{
	}
}
