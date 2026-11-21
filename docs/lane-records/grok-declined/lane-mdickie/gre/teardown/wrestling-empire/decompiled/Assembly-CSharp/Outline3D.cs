using System;
using System.Collections.Generic;
using System.Linq;
using UnityEngine;

[DisallowMultipleComponent]
public class Outline3D : MonoBehaviour
{
	public enum IFEPJJKAMOB
	{
		OutlineAll,
		OutlineVisible,
		OutlineHidden,
		OutlineAndSilhouette,
		SilhouetteOnly
	}

	[Serializable]
	private class ListVector3
	{
		public List<Vector3> data;
	}

	private static HashSet<Mesh> PHOHBHONAKN = new HashSet<Mesh>();

	[SerializeField]
	private IFEPJJKAMOB outlineMode = IFEPJJKAMOB.OutlineVisible;

	[SerializeField]
	private Color outlineColor = new Color(0f, 0f, 0f, 0f);

	[Range(0f, 10f)]
	[SerializeField]
	private float outlineWidth = 2f;

	[Tooltip("Precompute enabled: Per-vertex calculations are performed in the editor and serialized with the object. Precompute disabled: Per-vertex calculations are performed at runtime in Awake(). This may cause a pause for large meshes.")]
	[SerializeField]
	[Header("Optional")]
	private bool precomputeOutline;

	[HideInInspector]
	[SerializeField]
	private List<Mesh> bakeKeys = new List<Mesh>();

	[SerializeField]
	[HideInInspector]
	private List<ListVector3> bakeValues = new List<ListVector3>();

	private Renderer[] POHBLPBPHAD;

	private Material MIEDIDLMGFE;

	private Material DHNACKJBDHC;

	private bool KLDFOJMBKPE;

	public IFEPJJKAMOB EOOBNLOOMHO
	{
		get
		{
			return outlineMode;
		}
		set
		{
			outlineMode = value;
			KLDFOJMBKPE = true;
		}
	}

	public Color HDFEJHLCEDM
	{
		get
		{
			return outlineColor;
		}
		set
		{
			outlineColor = value;
			KLDFOJMBKPE = true;
		}
	}

	public float PJJBNIMEMDD
	{
		get
		{
			return outlineWidth;
		}
		set
		{
			outlineWidth = value;
			KLDFOJMBKPE = true;
		}
	}

	private void OnValidate()
	{
		KLDFOJMBKPE = true;
		if ((!precomputeOutline && bakeKeys.Count != 0) || bakeKeys.Count != bakeValues.Count)
		{
			bakeKeys.Clear();
			bakeValues.Clear();
		}
		if (precomputeOutline && bakeKeys.Count == 0)
		{
			IPNIHBPMMLG();
		}
	}

	private void JKKFFIJHFON(Mesh DBGOBBDLPKF, Material[] NIHPABCHEEB)
	{
		if (DBGOBBDLPKF.subMeshCount != 1 && DBGOBBDLPKF.subMeshCount <= NIHPABCHEEB.Length)
		{
			DBGOBBDLPKF.subMeshCount++;
			DBGOBBDLPKF.SetTriangles(DBGOBBDLPKF.triangles, DBGOBBDLPKF.subMeshCount - 1);
		}
	}

	private void EBBJAJOBFIJ()
	{
		DHNACKJBDHC.SetColor("_OutlineColor", outlineColor);
		switch (outlineMode)
		{
		case IFEPJJKAMOB.OutlineAll:
			MIEDIDLMGFE.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", outlineWidth);
			break;
		case IFEPJJKAMOB.OutlineVisible:
			MIEDIDLMGFE.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_ZTest", 4f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", outlineWidth);
			break;
		case IFEPJJKAMOB.OutlineHidden:
			MIEDIDLMGFE.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_ZTest", 5f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", outlineWidth);
			break;
		case IFEPJJKAMOB.OutlineAndSilhouette:
			MIEDIDLMGFE.SetFloat("_ZTest", 4f);
			DHNACKJBDHC.SetFloat("_ZTest", 8f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", outlineWidth);
			break;
		case IFEPJJKAMOB.SilhouetteOnly:
			MIEDIDLMGFE.SetFloat("_ZTest", 4f);
			DHNACKJBDHC.SetFloat("_ZTest", 5f);
			DHNACKJBDHC.SetFloat("_OutlineWidth", 0f);
			break;
		}
	}

	private List<Vector3> AJMGAOGBGOC(Mesh DBGOBBDLPKF)
	{
		IEnumerable<IGrouping<Vector3, KeyValuePair<Vector3, int>>> enumerable = from pair in DBGOBBDLPKF.vertices.Select((Vector3 vertex, int index) => new KeyValuePair<Vector3, int>(vertex, index))
			group pair by pair.Key;
		List<Vector3> list = new List<Vector3>(DBGOBBDLPKF.normals);
		foreach (IGrouping<Vector3, KeyValuePair<Vector3, int>> item in enumerable)
		{
			if (item.Count() == 1)
			{
				continue;
			}
			Vector3 zero = Vector3.zero;
			foreach (KeyValuePair<Vector3, int> item2 in item)
			{
				zero += list[item2.Value];
			}
			zero.Normalize();
			foreach (KeyValuePair<Vector3, int> item3 in item)
			{
				list[item3.Value] = zero;
			}
		}
		return list;
	}

	private void Update()
	{
		if (KLDFOJMBKPE)
		{
			KLDFOJMBKPE = false;
			EBBJAJOBFIJ();
		}
	}

	private void Awake()
	{
		POHBLPBPHAD = GetComponentsInChildren<Renderer>();
		MIEDIDLMGFE = UnityEngine.Object.Instantiate(Resources.Load<Material>("Materials/OutlineMask"));
		DHNACKJBDHC = UnityEngine.Object.Instantiate(Resources.Load<Material>("Materials/OutlineFill"));
		MIEDIDLMGFE.name = "OutlineMask (Instance)";
		DHNACKJBDHC.name = "OutlineFill (Instance)";
		KKEBCOFLILG();
		KLDFOJMBKPE = true;
	}

	private void KKEBCOFLILG()
	{
		MeshFilter[] componentsInChildren = GetComponentsInChildren<MeshFilter>();
		foreach (MeshFilter meshFilter in componentsInChildren)
		{
			if (PHOHBHONAKN.Add(meshFilter.sharedMesh))
			{
				int num = bakeKeys.IndexOf(meshFilter.sharedMesh);
				List<Vector3> uvs = ((num >= 0) ? bakeValues[num].data : AJMGAOGBGOC(meshFilter.sharedMesh));
				meshFilter.sharedMesh.SetUVs(3, uvs);
				Renderer component = meshFilter.GetComponent<Renderer>();
				if (component != null)
				{
					JKKFFIJHFON(meshFilter.sharedMesh, component.sharedMaterials);
				}
			}
		}
		SkinnedMeshRenderer[] componentsInChildren2 = GetComponentsInChildren<SkinnedMeshRenderer>();
		foreach (SkinnedMeshRenderer skinnedMeshRenderer in componentsInChildren2)
		{
			if (PHOHBHONAKN.Add(skinnedMeshRenderer.sharedMesh))
			{
				skinnedMeshRenderer.sharedMesh.uv4 = new Vector2[skinnedMeshRenderer.sharedMesh.vertexCount];
				JKKFFIJHFON(skinnedMeshRenderer.sharedMesh, skinnedMeshRenderer.sharedMaterials);
			}
		}
	}

	private void OnDestroy()
	{
		UnityEngine.Object.Destroy(MIEDIDLMGFE);
		UnityEngine.Object.Destroy(DHNACKJBDHC);
	}

	private void OnEnable()
	{
		Renderer[] pOHBLPBPHAD = POHBLPBPHAD;
		foreach (Renderer obj in pOHBLPBPHAD)
		{
			List<Material> list = obj.sharedMaterials.ToList();
			list.Add(MIEDIDLMGFE);
			list.Add(DHNACKJBDHC);
			obj.materials = list.ToArray();
			KKEBCOFLILG();
			KLDFOJMBKPE = true;
		}
	}

	private void OnDisable()
	{
		Renderer[] pOHBLPBPHAD = POHBLPBPHAD;
		foreach (Renderer obj in pOHBLPBPHAD)
		{
			List<Material> list = obj.sharedMaterials.ToList();
			list.Remove(MIEDIDLMGFE);
			list.Remove(DHNACKJBDHC);
			obj.materials = list.ToArray();
		}
	}

	private void IPNIHBPMMLG()
	{
		HashSet<Mesh> hashSet = new HashSet<Mesh>();
		MeshFilter[] componentsInChildren = GetComponentsInChildren<MeshFilter>();
		foreach (MeshFilter meshFilter in componentsInChildren)
		{
			if (hashSet.Add(meshFilter.sharedMesh))
			{
				List<Vector3> data = AJMGAOGBGOC(meshFilter.sharedMesh);
				bakeKeys.Add(meshFilter.sharedMesh);
				bakeValues.Add(new ListVector3
				{
					data = data
				});
			}
		}
	}
}
