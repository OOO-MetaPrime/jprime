delete from jprime_globalsettings.jp_globalsettings where code in (
   'files.limits.allowExts'
);

insert into jprime_globalsettings.jp_globalsettings(code, property, value)
values   ('files.limits.allowExts',
          '{"code": "files.limits.allowExts", "name": "Разрешенные для загрузки расширения файлов", "type": "stringArray", "mandatory": false}',
          '{"stringArrayValue": ["pdf","doc","docx","xls","xlsx","ppt","pptx","jpg","jpeg","png","xml","zip","rar","7z","txt","csv","rtf","html","sig","p7s"]}')
on conflict (code)
do update set property = excluded.property, value = excluded.value;