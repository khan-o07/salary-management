INSERT INTO employee(id,name,country,department,title)
SELECT x,
 ARRAY_GET(ARRAY['Ava','Maya','Omar','Liam','Zoe','Sam','Kai','Aria','Leo','Noah','Priya'],1+MOD(x,11))
 || ' ' || ARRAY_GET(ARRAY['Chen','Khan','Patel','Jones','Shah','Reed','Lewis','Kim','Bell','Ali','Scott','Park','Das'],1+MOD(x,13)),
 ARRAY_GET(ARRAY['Canada','India','United Kingdom','United States'],1+MOD(x,4)),
 ARRAY_GET(ARRAY['Engineering','Finance','Marketing','Operations','Sales'],1+MOD(x,5)),
 ARRAY_GET(ARRAY['Engineer','Analyst','Strategist','Coordinator','Account Executive'],1+MOD(x,5))
FROM SYSTEM_RANGE(1,10000)
WHERE NOT EXISTS (SELECT 1 FROM employee);

INSERT INTO revision(employee_id,version,amount,changed_at,reason)
SELECT id,1,(40000+MOD(id*7919,90001)) *
 CASE country WHEN 'India' THEN 15 WHEN 'Canada' THEN 1.25 WHEN 'United Kingdom' THEN 0.75 ELSE 1 END,
 TIMESTAMP WITH TIME ZONE '2025-01-01 00:00:00+00','Opening balance'
FROM employee e WHERE NOT EXISTS (SELECT 1 FROM revision WHERE employee_id=e.id);
