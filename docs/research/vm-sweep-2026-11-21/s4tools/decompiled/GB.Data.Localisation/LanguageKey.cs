using System;
using Cpp2IlInjected;
using UnityEngine.Localization;
using UnityEngine.Localization.Metadata;

namespace GB.Data.Localisation;

[Serializable]
[Cpp2IlInjected.Token(Token = "0x20006C0")]
[Metadata(AllowedTypes = MetadataType.StringTable)]
[DisplayName("Language Key", null)]
public class LanguageKey : IMetadata
{
	[Cpp2IlInjected.FieldOffset(Offset = "0x10")]
	[Cpp2IlInjected.Token(Token = "0x400226E")]
	public string name;

	[Cpp2IlInjected.Token(Token = "0x60028A7")]
	[Cpp2IlInjected.Address(RVA = "0x365E40", Offset = "0x364E40", VA = "0x180365E40")]
	public LanguageKey()
	{
	}
}
