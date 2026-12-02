delete from jprime_globalsettings.jp_globalsettings where code in (
  'files.limits.allowExts.enabled'
);

insert into jprime_globalsettings.jp_globalsettings(code, property, value)
values  ('files.limits.allowExts.enabled',
         '{"code": "files.limits.allowExts.enabled", "name": "Ограничивать загрузку разрешенными расширениями файлов", "type": "boolean", "mandatory": false}',
         '{"booleanValue": true}')
on conflict (code)
do update set property = excluded.property, value = excluded.value;