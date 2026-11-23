for path in ['fixed_BANNON_v150.html', 'fixed_BANNON_v150.src.html']:
    s = open(path, encoding='utf-8').read()
    fixes = [
        ("const warm=new THREE.PointLight(accentCol, 0.4, 16);   // v2 playtest: was 0.75 warm.position.set(0,1.2,-3); arenaGroup.add(warm);",
         "const warm=new THREE.PointLight(accentCol, 0.4, 16); warm.position.set(0,1.2,-3); arenaGroup.add(warm);   // v2 playtest: was 0.75"),
        ("const apronGlow=new THREE.PointLight(accentCol, 0.3, 8);   // v2 playtest: was 0.50 apronGlow.position.set(0,-0.6,0); arenaGroup.add(apronGlow);",
         "const apronGlow=new THREE.PointLight(accentCol, 0.3, 8); apronGlow.position.set(0,-0.6,0); arenaGroup.add(apronGlow);   // v2 playtest: was 0.50"),
        ("const sl0=new THREE.SpotLight(acc, 0.9, 26, Math.PI/6, 0.4);   // v2 playtest: was 2.2 sl0.position.set(0,8,stageZ+2); sl0.target.position.set(0,0,0); group.add(sl0); group.add(sl0.target);",
         "const sl0=new THREE.SpotLight(acc, 0.9, 26, Math.PI/6, 0.4); sl0.position.set(0,8,stageZ+2); sl0.target.position.set(0,0,0); group.add(sl0); group.add(sl0.target);   // v2 playtest: was 2.2"),
    ]
    for old, new in fixes:
        c = s.count(old)
        assert c == 1, "%s: count=%d for %r" % (path, c, old[:50])
        s = s.replace(old, new)
    open(path, 'w', encoding='utf-8').write(s)
    print(path, "fixed")
