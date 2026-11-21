using Cpp2IlInjected;

namespace SuperGenius.Scripts.Fracture.Utilities;

[Cpp2IlInjected.Token(Token = "0x20002E9")]
public enum ShardColliderType
{
	[Cpp2IlInjected.Token(Token = "0x400101E")]
	None,
	[Cpp2IlInjected.Token(Token = "0x400101F")]
	Sphere,
	[Cpp2IlInjected.Token(Token = "0x4001020")]
	Box,
	[Cpp2IlInjected.Token(Token = "0x4001021")]
	ConvexMesh,
	[Cpp2IlInjected.Token(Token = "0x4001022")]
	Mesh
}
