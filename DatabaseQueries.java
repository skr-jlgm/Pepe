package mx.sekura.siomigration.service.utils;

public final class DatabaseQueries {
    // Constructor privado para evitar instanciación
    private DatabaseQueries() {
        throw new AssertionError("No se puede instanciar esta clase");
    }

    public static final String SELECT_ALL_POLIZAS_CORREGIDO = """
            SELECT DISTINCT 
                          'workorderIdMl'                         = p.POLIZA
                          ,'areaId'                                 = 1
                          ,'lineBusinessId'                        = RAM.ID_RAMOKERNO
                          ,'subLineBusinessId'                     = RAM.ID_SUBRAMOKERNO
                          ,'documentNumber'                         = p.NO_POLIZA
                          ,'renewable'                             = p.RENOVABLE
                          ,'customerId'                             = CL.CUSTOMER_ID
                          ,'addressId'                             = 1
                          ,'insurerId'                             = c.ID_INSURER
                          ,'agentId'                                 = AGS.ID_AGENT
                          ,'executiveId'                             = 475
                          ,'startDate'                            = FORMAT(p.VIGENCIA_DE ,'yyyy-MM-dd')
                          ,'endDate'                                 = FORMAT(p.VIGENCIA_A ,'yyyy-MM-dd')
                          ,'seniorityDate'                        = FORMAT(p.VIGENCIA_DE ,'yyyy-MM-dd')
                          ,'renovationNumber'                     = 1
                          ,'currencyTypeId'                         = CASE p.MONEDA WHEN 1 THEN 3 WHEN 2 THEN 1 ELSE p.MONEDA END
                          ,'exchangeRate'                         = CASE p.MONEDA WHEN 1 THEN 1 ELSE  RC.CAMBIO END\s
                          ,'paymentSpanId'                         = tps.ID_PAYMENT_SPAN
                          ,'sellerId'                             = te.ID
                          ,'productionPercentage'                    = 100
                          ,'catSponsorId'                            = NULL
                          ,'reference'                            = 'MIGRACION MTY'
                          ,'reference2'                             = p.POL_RENOVO
                          ,'reference3'                             = CONVERT( varchar(50), ts.ID )
                          ,'groupId'                              = isnull(ID_GROUPER, 39119)
                          ,'subGroupId'                             = NULL
                          ,'subSubGroupId'                         = NULL
                          ,'concept'                                = p.ETIQUETA
                          ,'otFolio'                                 = ''
                          ,'catAttentionStructureId'                 = RAM.idLinea
                          ,'catOfficeId'                             = 1
                          ,'observations'                          = p.NOTAS
                          ,'netPremium'                             = P.PRIMA_NETA
                          ,'policyRights'                         = 0
                          ,'policyRightsPercentage'                 = 0
                          ,'surcharge'                            = P.RECARGOS
                          ,'surchargePercentage'                    = 0
                          ,'shippingCost'                            = CASE WHEN P.TIPO=2 THEN CONVERT(  decimal(12,2) ,ISNULL(PA.DERECHO,P.DERECHO),3) ELSE CONVERT( decimal(12,2) ,P.DERECHO,3) END
                          ,'futures'                                = 0
                          ,'discount'                             = p.DESCUENTO
                          ,'discountPercentage'                     = 0
                          ,'administrationCost'                    = 0
                          ,'commissionMaquilaPercentage'             = 0
                          ,'commissionMaquilaAmount'                 = 0
                          ,'maquilaCost'                             = 0
                          ,'subtotal'                             =  P.PRIMA_TOTAL  - p.IVA\s
                          ,'iva'                                     = P.IVA\s
                          ,'ivaPercentage'                         = p.IMPUESTO
                          ,'totalPremium'                            =P.PRIMA_TOTAL\s
                          ,'commission'                            = 0
                          ,'commissionPercentage'                 = CASE ISNULL(PCOM.PRIMA_NETA,0) WHEN 0 THEN CASE P.COMISION WHEN 0 THEN ISNULL(CMAT.PRIMA_NETA,ISNULL(CMAT2.PRIMA_NETA,0)) ELSE P.COMISION END ELSE     CASE ISNULL(ISNULL(PA.PRIMA_NETA,P.PRIMA_NETA),0) WHEN 0 THEN 0 ELSE ROUND(((100 * (PCOM.PRIMA_NETA/CASE WHEN P1.MONEDA <> 1 THEN ISNULL(ISNULL(TC1.TCAMBIO,TC2.TCAMBIO),1) ELSE 1 END))/CASE WHEN ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA)=0 THEN 1 ELSE ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA) END),2) END END
                          ,'dateCapture'                             = FORMAT(p.FEC_REGISTRO,'yyyy-MM-dd')
                          ,'dateIssue'                             = FORMAT(p.FEC_EMISION,'yyyy-MM-dd')
                          ,'dateReceived'                         = FORMAT(p.FECHA,'yyyy-MM-dd')
                          ,'dateShip'                                = FORMAT(p.FECHA,'yyyy-MM-dd')
                          ,'folio'                                = convert( varchar(100), p.SERIE)
                          ,'status'                                 = 'ACTIVO'
                          ,'createUser'                             = tep.ID
                         FROM  SIOV2_179..POLIZAS P WITH(NOLOCK)
            
                          INNER JOIN Proceso.dbo.tmpisurer_sioF C WITH(NOLOCK) ON C.CIA=P.CIA
                          INNER JOIN Proceso.dbo.tmpcustomer_sioF CL WITH(NOLOCK) ON CL.CLIENTE=P.CLIENTE
                          INNER JOIN SIOV2_179..GRUPOS_DET_SIOV3 GD3 WITH(NOLOCK) ON GD3.POLIZA=P.POLIZA AND GD3.STATUS=1
                          INNER JOIN SIOV2_179..GRUPOS_SIOV3 G3 WITH(NOLOCK) ON G3.GRUPO=GD3.GRUPO AND G3.AGENTE=1 AND G3.STATUS=1
            
                          inner JOIN SIOV2_179..EJECUTIVOS E WITH(NOLOCK) ON E.EJECUTIVO=G3.EJECUTIVO
                          LEFT JOIN SIOV2_179..EJECUTIVOS E2 WITH(NOLOCK) ON E2.EJECUTIVO=P.EJECUTIVO AND E2.STATUS=1
                          INNER JOIN SIOV2_179..RAMO R WITH(NOLOCK) ON R.RAMO=P.RAMO
                          INNER JOIN Proceso.dbo.tmpagent_sioF AGS WITH(NOLOCK) ON AGS.id_CIA=C.CIA AND AGS.AGENT_key=P.AGENTE
                          INNER JOIN Proceso.dbo.RAMO RAM WITH(NOLOCK) ON RAM.ID_SUBRAMO=P.RAMO  AND RAM.ID_RAMO = P.TIPO
                          INNER JOIN SIOV2_179..MONEDA M WITH(NOLOCK) ON M.MONEDA=P.MONEDA
                          INNER JOIN Proceso.dbo.tmpPaymentSpan_SIO tps ON p.FORPAG = tps.FORMPAG
                          INNER JOIN SIOV2_179..FORCOB FC WITH(NOLOCK) ON FC.FORCOB=P.CAT
                          LEFT JOIN SIOV2_179..POLIZAS P1 WITH(NOLOCK) ON P1.POLIZA=P.POLIZA AND P1.SERIE=1
                          LEFT JOIN SIOV2_179..POL_AUTOS PA WITH(NOLOCK) ON PA.POLIZA=P.POLIZA AND PA.SERIE=P.SERIE
                          LEFT JOIN SIOV2_179..POL_AUTOS PA2 WITH(NOLOCK) ON PA2.POLIZA=P.POLIZA AND PA2.SERIE=1 AND PA2.INCISO=1
                          LEFT JOIN SIOV2_179..POL_AUTOS PA1 WITH(NOLOCK) ON PA1.POLIZA=P.POLIZA AND PA1.INCISO=PA.INCISO AND PA1.SERIE=(SELECT MAX(SERIE) FROM SIOV2_179..POL_AUTOS WHERE POLIZA=P.POLIZA AND STATUS=1)
                          LEFT JOIN SIOV2_179..RECIBOS RC WITH(NOLOCK) ON RC.POLIZA=P.POLIZA AND RC.SERIE=P.SERIE AND RC.RECIBO=1 AND RC.INCISO=(SELECT MIN(INCISO) FROM SIOV2_179..RECIBOS WHERE POLIZA=RC.POLIZA AND SERIE=RC.SERIE AND RECIBO=1)
                          LEFT JOIN SIOV2_179..POLIZAS_COMISIONES PCOM WITH(NOLOCK) ON PCOM.POLIZA=P.POLIZA AND PCOM.SERIE=1 AND PCOM.INCISO=1
                          LEFT JOIN SIOV2_179..tCAMBIO TC1 WITH(NOLOCK) ON TC1.CIA=P.CIA AND TC1.MONEDA=P.MONEDA AND TC1.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179..TCAMBIO WHERE CIA=P.CIA AND MONEDA=P.MONEDA AND FECHA<ISNULL(PCOM.FECHA,GETDATE()))
                          LEFT JOIN SIOV2_179..tCAMBIO TC2 WITH(NOLOCK) ON TC2.CIA=9999  AND TC2.MONEDA=P.MONEDA AND TC2.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179..TCAMBIO where CIA=9999  AND MONEDA=P.MONEDA AND FECHA<ISNULL(PCOM.FECHA,GETDATE()))
                          INNER JOIN SIOV2_179..SOCIOS S WITH(NOLOCK) ON S.SOCIO>0
                          LEFT JOIN SIOV2_179..COMISIONES_MAT CMAT WITH(NOLOCK) ON CMAT.CIA=P.CIA AND CMAT.TIPO=P.TIPO AND CMAT.RAMO=P.RAMO AND CMAT.AGENTE=P.AGENTE
                          LEFT JOIN SIOV2_179..COMISIONES_MAT CMAT2 WITH(NOLOCK) ON CMAT2.CIA=P.CIA AND CMAT2.TIPO=P.TIPO AND CMAT2.RAMO=P.RAMO AND CMAT2.AGENTE=''
                          LEFT JOIN SIOV2_179..GRUPOS_SIOV3 G31 WITH(NOLOCK) ON G31.GRUPO=(SELECT TOP 1 IGDS.GRUPO
                            FROM SIOV2_179..GRUPOS_DET_SIOV3 IGDS WITH(NOLOCK)
                                  INNER JOIN SIOV2_179..GRUPOS_SIOV3 IGS WITH(NOLOCK) ON IGS.GRUPO=IGDS.GRUPO AND IGS.AGENTE=0 AND IGS.STATUS=1
                                  WHERE IGDS.POLIZA=P.POLIZA AND IGDS.STATUS=1)
                          INNER JOIN Proceso.dbo.tmpseller_sioF te ON te.CLIENTE = G3.EJECUTIVO
                          INNER JOIN Proceso.dbo.tmpejecutivo_sio ts ON p.EJECUTIVO = ts.EJECUTIVO
                          INNER JOIN Proceso.dbo.tmpejecutivo_sio tep ON p.PASS_CREACION  = tep.EJECUTIVO
                          LEFT JOIN PROCESO.DBO.tmpgrupo_sio tgs2 ON G31.GRUPO = tgs2.GRUPO
                              LEFT OUTER JOIN SIOV2_179..vVendedoresAER v   WITH(NOLOCK) ON  G3.GRUPO  = v.GRUPO
            
                           WHERE P.STATUS IN(3,6)
                           AND P.SERIE = 1
                         AND P.TIPO <> 8
                           group by P.POLIZA ,P.SERIE,P1.NO_POLIZA,P.ETIQUETA,P.CLIENTE,CL.CUSTOMER_ID, P.NOTAS,RC.CAMBIO
                              ,P.SERIE,P.ENDOSO,P.STATUS, P.CAT, P.TIPO, P.RENOVABLE, p.DESCUENTO, P.IMPUESTO, P.FECHA
                              , RAM.ID_RAMOKERNO    ,RAM.ID_SUBRAMOKERNO, RAM.idLinea
                              ,P.AGENTE,C.ID_INSURER
                              ,G3.NOMBRE,P.VIGENCIA_DE,P.VIGENCIA_A, P.PRIMA_NETA,P.MONEDA,P.PRIMA_NETA,PA.PRIMA_NETA,
                              P.DERECHO,PA.DERECHO,p.recargos,pA.recargos,p.iva,pA.iva,p.prima_total,pA.prima_total,P.COMISION,P.FEC_CREACION--, E4.NOMBRE
                              , M.ABREVIA
                              ,p1.status,CL.CLIENTE,P.FEC_REGISTRO,P.FEC_EMISION,p.NO_POLIZA
                              ,P.POL_RENOVO, RC.STATUS,RC.PRIMA_TOTAL
                              ,PA.PRIMA_NETA, PA.INCISO, PA.MODELO, PA.DESCRIPCION, PA.CONDUCTOR, PA.NO_SERIE, PA.REFERENCIA1, P.SE_RENOVO,
                              PA1.PRIMA_NETA, PA1.INCISO, PA1.MODELO, PA1.DESCRIPCION, PA1.CONDUCTOR, PA1.NO_SERIE, PA1.REFERENCIA1,  P1.RENOVABLE, FC.DESCRIPCION, P.ENDOSOID
                              , CMAT.PRIMA_NETA, CMAT2.PRIMA_NETA,
                              PCOM.PRIMA_NETA,P1.TIPO,P1.MONEDA,RC.PRIMA_NETA,PA2.PRIMA_NETA,P1.PRIMA_NETA
                              , v.st_negocio, v.st_oficina
                          ,G31.NOMBRE ,TC1.TCAMBIO,TC2.TCAMBIO,P1.DESCUENTO
                          , tps.ID_PAYMENT_SPAN, ts.ID, tep.ID, te.ID, ID_GROUPER, AGS.ID_AGENT
                          ORDER BY P.POLIZA 
            """;

    public static final String SELECT_ALL_POLIZAS ="SELECT DISTINCT\n" +
            "    'workorderIdMl'                         = p.POLIZA\n" +
            "    ,'areaId'                                 = 1\n" +
            "    ,'lineBusinessId'                        = RAM.ID_RAMOKERNO\n" +
            "    ,'subLineBusinessId'                     = RAM.ID_SUBRAMOKERNO\n" +
            "    ,'documentNumber'                         = p.NO_POLIZA\n" +
            "    ,'renewable'                             = p.RENOVABLE\n" +
            "    ,'customerId'                             = CL.CUSTOMER_ID\n" +
            "    ,'addressId'                             = 1\n" +
            "    ,'insurerId'                             = c.ID_INSURER\n" +
            "    ,'agentId'                                 = AGS.ID_AGENT\n" +
            "    ,'executiveId'                             = 475\n" +
            "    ,'startDate'                            = FORMAT(p.VIGENCIA_DE ,'yyyy-MM-dd')\n" +
            "    ,'endDate'                                 = FORMAT(p.VIGENCIA_A ,'yyyy-MM-dd')\n" +
            "    ,'seniorityDate'                        = FORMAT(p.VIGENCIA_DE ,'yyyy-MM-dd')\n" +
            "    ,'renovationNumber'                     = 1\n" +
            "    ,'currencyTypeId'                         = CASE p.MONEDA WHEN 1 THEN 3 WHEN 2 THEN 1 ELSE p.MONEDA END\n" +
            "    ,'exchangeRate'                         = CASE p.MONEDA WHEN 1 THEN 1 ELSE  RC.CAMBIO END /*TipoCambio*/\n" +
            "    ,'paymentSpanId'                         = tps.ID_PAYMENT_SPAN\n" +
            "    ,'sellerId'                             = te.ID\n" +
            "    ,'productionPercentage'                    = 100\n" +
            "    ,'catSponsorId'                            = NULL\n" +
            "    ,'reference'                            = 'MIGRACION MTY'\n" +
            "    ,'reference2'                             = p.POL_RENOVO\n" +
            "    ,'reference3'                             = CONVERT( varchar(50), ts.ID )\n" +
            "    ,'groupId'                              = isnull(ID_GROUPER, 39119)" +
            "    ,'subGroupId'                             = NULL\n" +
            "    ,'subSubGroupId'                         = NULL\n" +
            "    ,'concept'                                = p.ETIQUETA\n" +
            "    ,'otFolio'                                 = ''\n" +
            "    ,'catAttentionStructureId'                 = RAM.idLinea\n" +
            "    ,'catOfficeId'                             = 1\n" +
            "    ,'observations'                          = p.NOTAS\n" +
            "    ,'netPremium'                             = CONVERT( decimal(12,2) ,ISNULL(PA.PRIMA_NETA,P.PRIMA_NETA),3)\n" +
            "    ,'policyRights'                         = 0\n" +
            "    ,'policyRightsPercentage'                 = 0\n" +
            "    ,'surcharge'                            = CASE WHEN P.TIPO=2 THEN CONVERT(  decimal(12,2) ,ISNULL(PA.RECARGOS,P.RECARGOS),3) ELSE CONVERT( decimal(12,2),P.RECARGOS,3) END\n" +
            "    ,'surchargePercentage'                    = 0\n" +
            "    ,'shippingCost'                            = CASE WHEN P.TIPO=2 THEN CONVERT(  decimal(12,2) ,ISNULL(PA.DERECHO,P.DERECHO),3) ELSE CONVERT( decimal(12,2) ,P.DERECHO,3) END\n" +
            "    ,'futures'                                = 0\n" +
            "    ,'discount'                             = p.DESCUENTO\n" +
            "    ,'discountPercentage'                     = 0\n" +
            "    ,'administrationCost'                    = 0\n" +
            "    ,'commissionMaquilaPercentage'             = 0\n" +
            "    ,'commissionMaquilaAmount'                 = 0\n" +
            "    ,'maquilaCost'                             = 0\n" +
            "    ,'subtotal'                             = CASE WHEN P.TIPO=2 THEN CONVERT(VARCHAR(30),ISNULL(PA.PRIMA_TOTAL,P.PRIMA_TOTAL),3) ELSE CONVERT(VARCHAR(30),P.PRIMA_TOTAL,3) END - p.IVA\n" +
            "    ,'iva'                                     = CASE WHEN P.TIPO=2 THEN CONVERT( decimal(12,2) ,ISNULL(PA.IVA,P.IVA),3) ELSE CONVERT( decimal(12,2) ,P.IVA,3) END\n" +
            "    ,'ivaPercentage'                         = p.IMPUESTO\n" +
            "    ,'totalPremium'                            = CASE WHEN P.TIPO=2 THEN CONVERT( decimal(12,2) ,ISNULL(PA.PRIMA_TOTAL,P.PRIMA_TOTAL),3) ELSE CONVERT( decimal(12,2) ,P.PRIMA_TOTAL,3) END\n" +
            "    ,'commission'                            = 0\n" +
            "    ,'commissionPercentage'                 = CASE ISNULL(PCOM.PRIMA_NETA,0) WHEN 0 THEN CASE P.COMISION WHEN 0 THEN ISNULL(CMAT.PRIMA_NETA,ISNULL(CMAT2.PRIMA_NETA,0)) ELSE P.COMISION END ELSE     CASE ISNULL(ISNULL(PA.PRIMA_NETA,P.PRIMA_NETA),0) WHEN 0 THEN 0 ELSE ROUND(((100 * (PCOM.PRIMA_NETA/CASE WHEN P1.MONEDA <> 1 THEN ISNULL(ISNULL(TC1.TCAMBIO,TC2.TCAMBIO),1) ELSE 1 END))/CASE WHEN ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA)=0 THEN 1 ELSE ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA) END),2) END END\n" +
            "    ,'dateCapture'                             = FORMAT(p.FEC_REGISTRO,'yyyy-MM-dd')\n" +
            "    ,'dateIssue'                             = FORMAT(p.FEC_EMISION,'yyyy-MM-dd')\n" +
            "    ,'dateReceived'                         = FORMAT(p.FECHA,'yyyy-MM-dd')\n" +
            "    ,'dateShip'                                = FORMAT(p.FECHA,'yyyy-MM-dd')\n" +
            "    ,'folio'                                = convert( varchar(100), p.SERIE)\n" +
            "    ,'status'                                 = 'ACTIVO'\n" +
            "    ,'createUser'                             = tep.ID\n" +
            " FROM  SIOV2_179..POLIZAS P WITH(NOLOCK)\n" +
            "\n" +
            "    INNER JOIN Proceso.dbo.tmpisurer_sioF C WITH(NOLOCK) ON C.CIA=P.CIA\n" +
            "    INNER JOIN Proceso.dbo.tmpcustomer_sioF CL WITH(NOLOCK) ON CL.CLIENTE=P.CLIENTE\n" +
            "    INNER JOIN SIOV2_179..GRUPOS_DET_SIOV3 GD3 WITH(NOLOCK) ON GD3.POLIZA=P.POLIZA AND GD3.STATUS=1\n" +
            "    INNER JOIN SIOV2_179..GRUPOS_SIOV3 G3 WITH(NOLOCK) ON G3.GRUPO=GD3.GRUPO AND G3.AGENTE=1 AND G3.STATUS=1\n" +
            "\n" +
            "    inner JOIN SIOV2_179..EJECUTIVOS E WITH(NOLOCK) ON E.EJECUTIVO=G3.EJECUTIVO\n" +
            "    LEFT JOIN SIOV2_179..EJECUTIVOS E2 WITH(NOLOCK) ON E2.EJECUTIVO=P.EJECUTIVO AND E2.STATUS=1\n" +
            "    INNER JOIN SIOV2_179..RAMO R WITH(NOLOCK) ON R.RAMO=P.RAMO\n" +
            "    INNER JOIN Proceso.dbo.tmpagent_sioF AGS WITH(NOLOCK) ON AGS.id_CIA=C.CIA AND AGS.AGENT_key=P.AGENTE\n" +
            "    INNER JOIN Proceso.dbo.RAMO RAM WITH(NOLOCK) ON RAM.ID_SUBRAMO=P.RAMO  AND RAM.ID_RAMO = P.TIPO\n" +
            "    INNER JOIN SIOV2_179..MONEDA M WITH(NOLOCK) ON M.MONEDA=P.MONEDA\n" +
            "    INNER JOIN Proceso.dbo.tmpPaymentSpan_SIO tps ON p.FORPAG = tps.FORMPAG\n" +
            "    INNER JOIN SIOV2_179..FORCOB FC WITH(NOLOCK) ON FC.FORCOB=P.CAT\n" +
            "    LEFT JOIN SIOV2_179..POLIZAS P1 WITH(NOLOCK) ON P1.POLIZA=P.POLIZA AND P1.SERIE=1\n" +
            "    LEFT JOIN SIOV2_179..POL_AUTOS PA WITH(NOLOCK) ON PA.POLIZA=P.POLIZA AND PA.SERIE=P.SERIE\n" +
            "    LEFT JOIN SIOV2_179..POL_AUTOS PA2 WITH(NOLOCK) ON PA2.POLIZA=P.POLIZA AND PA2.SERIE=1 AND PA2.INCISO=1\n" +
            "    LEFT JOIN SIOV2_179..POL_AUTOS PA1 WITH(NOLOCK) ON PA1.POLIZA=P.POLIZA AND PA1.INCISO=PA.INCISO AND PA1.SERIE=(SELECT MAX(SERIE) FROM SIOV2_179..POL_AUTOS WHERE POLIZA=P.POLIZA AND STATUS=1)\n" +
            "    LEFT JOIN SIOV2_179..RECIBOS RC WITH(NOLOCK) ON RC.POLIZA=P.POLIZA AND RC.SERIE=P.SERIE AND RC.RECIBO=1 AND RC.INCISO=(SELECT MIN(INCISO) FROM SIOV2_179..RECIBOS WHERE POLIZA=RC.POLIZA AND SERIE=RC.SERIE AND RECIBO=1)\n" +
            "    LEFT JOIN SIOV2_179..POLIZAS_COMISIONES PCOM WITH(NOLOCK) ON PCOM.POLIZA=P.POLIZA AND PCOM.SERIE=1 AND PCOM.INCISO=1\n" +
            "    LEFT JOIN SIOV2_179..tCAMBIO TC1 WITH(NOLOCK) ON TC1.CIA=P.CIA AND TC1.MONEDA=P.MONEDA AND TC1.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179..TCAMBIO WHERE CIA=P.CIA AND MONEDA=P.MONEDA AND FECHA<ISNULL(PCOM.FECHA,GETDATE()))\n" +
            "    LEFT JOIN SIOV2_179..tCAMBIO TC2 WITH(NOLOCK) ON TC2.CIA=9999  AND TC2.MONEDA=P.MONEDA AND TC2.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179..TCAMBIO where CIA=9999  AND MONEDA=P.MONEDA AND FECHA<ISNULL(PCOM.FECHA,GETDATE()))\n" +
            "    INNER JOIN SIOV2_179..SOCIOS S WITH(NOLOCK) ON S.SOCIO>0\n" +
            "    LEFT JOIN SIOV2_179..COMISIONES_MAT CMAT WITH(NOLOCK) ON CMAT.CIA=P.CIA AND CMAT.TIPO=P.TIPO AND CMAT.RAMO=P.RAMO AND CMAT.AGENTE=P.AGENTE\n" +
            "    LEFT JOIN SIOV2_179..COMISIONES_MAT CMAT2 WITH(NOLOCK) ON CMAT2.CIA=P.CIA AND CMAT2.TIPO=P.TIPO AND CMAT2.RAMO=P.RAMO AND CMAT2.AGENTE=''\n" +
            "    LEFT JOIN SIOV2_179..GRUPOS_SIOV3 G31 WITH(NOLOCK) ON G31.GRUPO=(SELECT TOP 1 IGDS.GRUPO\n" +
            "            FROM SIOV2_179..GRUPOS_DET_SIOV3 IGDS WITH(NOLOCK)\n" +
            "            INNER JOIN SIOV2_179..GRUPOS_SIOV3 IGS WITH(NOLOCK) ON IGS.GRUPO=IGDS.GRUPO AND IGS.AGENTE=0 AND IGS.STATUS=1\n" +
            "            WHERE IGDS.POLIZA=P.POLIZA AND IGDS.STATUS=1)\n" +
            "    INNER JOIN Proceso.dbo.tmpseller_sioF te ON te.CLIENTE = G3.EJECUTIVO\n" +
            "    INNER JOIN Proceso.dbo.tmpejecutivo_sio ts ON p.EJECUTIVO = ts.EJECUTIVO\n" +
            "    INNER JOIN Proceso.dbo.tmpejecutivo_sio tep ON p.PASS_CREACION  = tep.EJECUTIVO\n" +
            "    LEFT JOIN PROCESO.DBO.tmpgrupo_sio tgs2 ON G31.GRUPO = tgs2.GRUPO\n" +
            "        LEFT OUTER JOIN SIOV2_179..vVendedoresAER v   WITH(NOLOCK) ON  G3.GRUPO  = v.GRUPO\n" +
            "\n" +
            "     WHERE P.STATUS IN(3,6)\n" +
            "     AND P.SERIE = 1\n" +
            "\t AND P.TIPO <> 8\n" +
            "     group by P.POLIZA ,P.SERIE,P1.NO_POLIZA,P.ETIQUETA,P.CLIENTE,CL.CUSTOMER_ID, P.NOTAS,RC.CAMBIO\n" +
            "        ,P.SERIE,P.ENDOSO,P.STATUS, P.CAT, P.TIPO, P.RENOVABLE, p.DESCUENTO, P.IMPUESTO, P.FECHA\n" +
            "        , RAM.ID_RAMOKERNO    ,RAM.ID_SUBRAMOKERNO, RAM.idLinea\n" +
            "        ,P.AGENTE,C.ID_INSURER\n" +
            "        ,G3.NOMBRE,P.VIGENCIA_DE,P.VIGENCIA_A, P.PRIMA_NETA,P.MONEDA,P.PRIMA_NETA,PA.PRIMA_NETA,\n" +
            "        P.DERECHO,PA.DERECHO,p.recargos,pA.recargos,p.iva,pA.iva,p.prima_total,pA.prima_total,P.COMISION,P.FEC_CREACION--, E4.NOMBRE\n" +
            "        , M.ABREVIA\n" +
            "        ,p1.status,CL.CLIENTE,P.FEC_REGISTRO,P.FEC_EMISION,p.NO_POLIZA\n" +
            "        ,P.POL_RENOVO, RC.STATUS,RC.PRIMA_TOTAL\n" +
            "        ,PA.PRIMA_NETA, PA.INCISO, PA.MODELO, PA.DESCRIPCION, PA.CONDUCTOR, PA.NO_SERIE, PA.REFERENCIA1, P.SE_RENOVO,\n" +
            "        PA1.PRIMA_NETA, PA1.INCISO, PA1.MODELO, PA1.DESCRIPCION, PA1.CONDUCTOR, PA1.NO_SERIE, PA1.REFERENCIA1,  P1.RENOVABLE, FC.DESCRIPCION, P.ENDOSOID\n" +
            "        , CMAT.PRIMA_NETA, CMAT2.PRIMA_NETA,\n" +
            "        PCOM.PRIMA_NETA,P1.TIPO,P1.MONEDA,RC.PRIMA_NETA,PA2.PRIMA_NETA,P1.PRIMA_NETA\n" +
            "        , v.st_negocio, v.st_oficina\n" +
            "    ,G31.NOMBRE ,TC1.TCAMBIO,TC2.TCAMBIO,P1.DESCUENTO\n" +
            "    , tps.ID_PAYMENT_SPAN, ts.ID, tep.ID, te.ID, ID_GROUPER, AGS.ID_AGENT ORDER BY P.POLIZA ";

    public static final String SELECT_ALL_POLIZAS_ENDOSOS ="SELECT \n" +
            "    'endorsementIdMl' = p.SERIE\n" +
            "    ,'workorderIdMl' = p.POLIZA\n" +
            "    ,'documentNumber' = CASE WHEN ISNULL(p.NO_POLIZA,'') = '' THEN p.ETIQUETA ELSE p.NO_POLIZA END \n" +
            "    ,'endorsementTypeId' = CASE p.ENDOSO WHEN 4 THEN 1 WHEN 5 THEN 2 ELSE 3 END \n" +
            "    ,'prorogation' = 0\n" +
            "    ,'startDate' = FORMAT( p.VIGENCIA_DE, 'yyyy-MM-dd')\n" +
            "    ,'endDate' = FORMAT( p.VIGENCIA_A, 'yyyy-MM-dd')\n" +
            "    ,'productionPercentage' = 100\n" +
            "    ,'concept' = p.ETIQUETA\n" +
            "    ,'folio' = ''" +
            "    ,'reference' = p.REFERENCIA\n" +
            "    ,'observations' = ''\n" +
            "    ,'dateIssue' = FORMAT( p.FEC_EMISION,'yyyy-MM-dd')\n" +
            "    ,'endorsementAmount' = p.PRIMA_NETA \n" +
            "    ,'netPremium' =  p.PRIMA_NETA\n" +
            "    ,'discount' = p.DESCUENTO\n" +
            "    ,'shippingCost' = p.DERECHO\n" +
            "    ,'surcharge' =  p.RECARGOS\n" +
            "    ,'surchargePercentage' =  0\n" +
            "    ,'rights' = 0\n" +
            "    ,'rightsPercentage' = 0\n" +
            "    ,'administrationCosts' = 0\n" +
            "    ,'percentageCommissionMaquila' = 0\n" +
            "    ,'amountCommissionMaquila' = 0\n" +
            "    ,'maquilaCosts' = 0\n" +
            "    ,'subtotal' = p.PRIMA_TOTAL  - p.IVA\n" +
            "    ,'iva' =  p.IVA\n" +
            "    ,'ivaPercentage' =  p.IMPUESTO\n" +
            "    ,'totalPremium' = p.PRIMA_TOTAL\n" +
            "    ,'commission' =  0\n" +
            "    ,'percentageCommission' = p.COMISION\n" +
            "    ,'dateCapture' =  p.FECHA\n" +
            "    ,'dateIssue' = FORMAT( ISNULL(p.FEC_EMISION, p.FECHA) , 'yyyy-MM-dd')\n" +
            "    ,'dateReceived' = format( ISNULL(p.FEC_PROCESO, p.FECHA) , 'yyyy-MM-dd')\n" +
            "    ,'dateShip' = format( ISNULL(p.FEC_REGISTRO, p.FECHA) , 'yyyy-MM-dd')\n" +
            "    ,'status' = 'ACTIVO'\n" +
            "    ,'executiveUserId' = te.ID\n" +
            "    ,'createUser' = tep.ID\n" +
            "    FROM SIOV2_179.dbo.POLIZAS p \n" +
            "    INNER JOIN Proceso.dbo.tmpejecutivo_sio te ON p.EJECUTIVO = te.EJECUTIVO\n" +
            "    INNER JOIN Proceso.dbo.tmpejecutivo_sio tep ON p.PASS_CREACION  = tep.EJECUTIVO\n" +
            "    WHERE p.STATUS in (3,6)\n" +
            "    AND p.SERIE <> 1 \n" +
            "    order by p.SERIE ";

    public static final String SELECT_ALL_POLIZAS_ENDOSOS_TABLA_TEMP = """
            select *
               from Proceso.dbo.ENDOSOS_ALL
               order by workorderIdMl 
            """;

    public static final String RECIBOS_INCISOS_DETALLADO = """
        SELECT [receiptIdMl]
                          ,[idWorkorderMl]
                          ,[endorsementIdMl]
                          ,[policyNumber]
                          ,[insuredIdMl]
                          ,receiptNumber = CONVERT( varchar(250) ,[receiptNumber] )
                          ,[serie] = REPLACE(serie, CHAR(39) ,'' )
                          ,[netPremium]
                          ,[rightsPolicy]
                          ,[surcharge]
                          ,[futures]
                          ,[administrationCosts]
                          ,[maquilaCost]
                          ,[shippingCost]
                          ,[discount]
                          ,[iva]
                          ,[totalPremium]
                          ,[commission]
                          ,[commissionPercentage]
                          ,[dateIssue]
                          ,[dateReceived]
                          ,[dateShip]
                          ,[createDate]
                          ,[startDate]
                          ,[endDate]
                          ,[limitPaidDate]
                          ,liquidationNumber = CONVERT( varchar(250), [liquidationNumber] )
                          ,[liquidationComments]
                          ,[liquidationDate]
                          ,[status]
                          ,[statusDate] =   FORMAT( statusDate,'yyyy-MM-dd')
                          ,[vehicleIdLegacy]
                          ,[certificateName]
                          ,[vin]
                          ,[enrollment]
                          ,[endorsementType]
                          ,[endorsementDate]
                          ,[isReconciled]
                          ,[createdBy]
                          ,createdAt = FORMAT(createdAt,'dd/MM/yyyy hh:mm:ss')\s
                          ,[updatedBy]
                          ,[updatedAt] = FORMAT(updatedAt,'dd/MM/yyyy hh:mm:ss')\s
                          ,[brand]
                          ,[model]
                          ,[description]
                          ,[isEndorsement]
                          ,[endorsementNumber]
                          ,[workOrderCollectionId]
                          ,subparagraph = CONVERT( varchar(250) , [subparagraph] )
                          ,[vehicleIdMl]
                      FROM [Proceso].[dbo].[RECIBOSFLOTILLAS]
                      ORDER BY idWorkorderMl 
        """;

    public static  final String SELECT_ALL_POLIZAS_RECIBOS_CORREGIDO = """
          SELECT "receiptIdMl" = r.INDICE\s
        ,"idWorkorderMl" =  r.POLIZA\s
        ,endorsementIdMl = p.SERIE
        ,"policyNumber" = p.NO_POLIZA
        ,"companyName" = ''
        ,"externalNumber" =  convert( varchar(100), r.RECIBO )
        ,"serie" =  CONCAT('''',r.RECIBO,'/',r.TOTALRECIBOS )
        ,"netPremium" =  r.PRIMA_NETA
        ,"rightsPolicy" = 0
        ,"surcharge" =  r.RECARGOS
        ,"futures" =  0
        ,"administrationCosts" =  0
        ,"maquilaCost" = 0
        ,"shippingCost" =  r.DERECHO\s
        ,"discount" = r.DESCUENTO
        ,"iva" = r.IVA\s
        ,"totalPremium" =  r.PRIMA_TOTAL\s
        ,"commission" = \s
        (((( CASE WHEN P.SERIE <> 1 AND P.COMISION <> 0 THEN
                                                            P.COMISION
                                                            ELSE\s
                                                                    CASE ISNULL(PC.PRIMA_NETA,0) WHEN 0 THEN\s
                                                                                CASE P.COMISION WHEN 0 THEN\s
                                                                                ISNULL(CMAT.PRIMA_NETA,ISNULL(CMAT2.PRIMA_NETA,0))\s
                                                                                ELSE P.COMISION END\s
                                                                    ELSE ROUND((100 * (PC.PRIMA_NETA/ CASE WHEN P.MONEDA <> 1 THEN ISNULL(ISNULL(CM1.TCAMBIO,CM.TCAMBIO),1) ELSE 1 END))\s
                                                                    /\s
                                                                    CASE WHEN ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA)=0 THEN P.PRIMA_NETA ELSE ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA) END,2)\s
                                                                    END
                                                                END)/100) * R.PRIMA_NETA)*(ISNULL(CASE R.STATUS    WHEN 2 THEN CASE WHEN ISNULL(R.CAMBIO,1.00)>1.00 THEN R.CAMBIO ELSE ISNULL(CM1.TCAMBIO,CM.TCAMBIO) END WHEN 3 THEN CASE WHEN ISNULL(RP.CAMBIO,1.00)>1.00 THEN R.CAMBIO ELSE ISNULL(CM1.TCAMBIO,CM.TCAMBIO) END ELSE CASE WHEN ISNULL(R.CAMBIO,1.00)>1.00 THEN R.CAMBIO ELSE ISNULL(CM1.TCAMBIO,CM.TCAMBIO) END\s
                                                                    END, 1.00)))\s
        ,"commissionPercentage" =  0
        ,"dateIssue" =  FORMAT(p.FEC_EMISION,'yyyy-MM-dd')
        ,"dateReceived" =  FORMAT(r.FECHA,'yyyy-MM-dd')
        ,"dateShip" =  FORMAT(r.FECHA,'yyyy-MM-dd')
        ,"createDate" =  FORMAT(r.FECHA,'yyyy-MM-dd')
        ,"startDate" =  FORMAT(r.VIGENCIA_DE ,'yyyy-MM-dd')
        ,"endDate" =  FORMAT(r.VIGENCIA_A,'yyyy-MM-dd')
        ,"limitPaidDate" =  FORMAT(r.VENCIMIENTO,'yyyy-MM-dd')
        ,"liquidationNumber" = convert( varchar(100) , r.FOLIO_LIQ )
        ,"liquidationComments" =  ISNULL(rp.NOTA,'') --as comment
        ,"liquidationDate" =  FORMAT(rp.FEC_PAGO,'yyyy-MM-dd')
        ,"status" = CASE r.STATUS  WHEN 1 THEN 0
                    WHEN 2 THEN 1
                    WHEN 3 THEN 2
                    WHEN 4 THEN 3
                    WHEN 11 THEN 3
                    ELSE 4 END
        --,r.*
        FROM SIOV2_179.dbo.RECIBOS r
        LEFT JOIN SIOV2_179.dbo.RECIBOS_PAGOS rp ON r.FOLIO_PAGO = rp.FOLIO_PAGO
        INNER JOIN SIOV2_179.dbo.POLIZAS p ON r.POLIZA = p.POLIZA AND r.SERIE = p.SERIE --AND p.SERIE = 1
        LEFT JOIN SIOV2_179.dbo.POLIZAS_COMISIONES PC WITH (NOLOCK) ON PC.POLIZA=R.POLIZA AND PC.SERIE=1 AND PC.INCISO=1
        --LEFT JOIN POL_AUTOS PA WITH (NOLOCK) ON PA.POLIZA=Rc.POLIZA AND PA.INCISO=Rc.INCISO  AND PA.STATUS=1 --AND PA.SERIE=Rc.SERIE\s
        INNER JOIN SIOV2_179.dbo.POLIZAS P1 WITH (NOLOCK) ON P1.POLIZA=P.POLIZA AND P1.SERIE=1
        LEFT JOIN SIOV2_179.dbo.tCAMBIO CM WITH (NOLOCK) ON CM.CIA=9999 AND CM.MONEDA=P.MONEDA AND CM.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179.dbo.TCAMBIO where CIA=9999 AND MONEDA=CM.MONEDA AND FECHA<ISNULL(PC.FECHA,GETDATE()))
        LEFT JOIN SIOV2_179.dbo.tCAMBIO CM1 WITH (NOLOCK) ON CM1.CIA=P.CIA AND CM1.MONEDA=P.MONEDA AND CM1.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179.dbo.TCAMBIO WHERE CIA=P.CIA AND MONEDA=P.MONEDA AND FECHA<ISNULL(PC.FECHA,GETDATE()))
        LEFT JOIN SIOV2_179.dbo.POL_AUTOS PA2 WITH (NOLOCK) ON PA2.POLIZA=R.POLIZA AND PA2.SERIE=1 AND PA2.INCISO=1
        LEFT JOIN SIOV2_179.dbo.COMISIONES_MAT CMAT WITH (NOLOCK) ON CMAT.CIA=P.CIA AND CMAT.TIPO=P.TIPO AND CMAT.RAMO=P.RAMO AND CMAT.AGENTE=P.AGENTE
        LEFT JOIN SIOV2_179.dbo.COMISIONES_MAT CMAT2 WITH (NOLOCK) ON CMAT2.CIA=P.CIA AND CMAT2.TIPO=P.TIPO AND CMAT2.RAMO=P.RAMO AND CMAT2.AGENTE=''   \s
        WHERE P1.STATUS IN (3,6)
        AND p.TIPO <> 2
        GROUP BY r.INDICE , r.POLIZA , r.FECHA, r.VIGENCIA_DE , r.VIGENCIA_A, r.VENCIMIENTO, r.FOLIO_LIQ, r.STATUS,   r.RECIBO, r.TOTALRECIBOS\s
        , r.PRIMA_NETA, r.RECARGOS, r.DERECHO ,r.DESCUENTO,r.IVA , r.PRIMA_TOTAL, R.PRIMA_NETA,R.CAMBIO,p.NO_POLIZA,P.SERIE, P.COMISION
        , P.MONEDA, p.FEC_EMISION,P.PRIMA_NETA,PC.PRIMA_NETA,CMAT.PRIMA_NETA,CMAT2.PRIMA_NETA,CM1.TCAMBIO,CM.TCAMBIO,PA2.PRIMA_NETA
        ,P1.PRIMA_NETA, rp.NOTA, rp.FEC_PAGO,RP.CAMBIO
        ORDER BY r.INDICE 
        """;

    public static final String SELECT_ALL_POLIZAS_RECIBOS =" SELECT 'receiptIdMl' = r.INDICE \n" +
            ",'idWorkorderMl' =  r.POLIZA \n" +
            ",'policyNumber' = p.NO_POLIZA\n" +
            ",'companyName' = ''\n" +
            ",'externalNumber' = convert( varchar(100), r.RECIBO )\n" +
            ",'serie' =  CONCAT('''',r.RECIBO,'/',r.TOTALRECIBOS )\n" +
            ",'netPremium' =  r.PRIMA_NETA\n" +
            ",'rightsPolicy' = 0\n" +
            ",'surcharge' =  r.RECARGOS\n" +
            ",'futures' =  0\n" +
            ",'administrationCosts' =  0\n" +
            ",'maquilaCost' = 0\n" +
            ",'shippingCost' =  r.DERECHO \n" +
            ",'discount' = r.DESCUENTO\n" +
            ",'iva' = r.IVA \n" +
            ",'totalPremium' =  r.PRIMA_TOTAL \n" +
            ",'commission' =  \n" +
            "(((( CASE WHEN P.SERIE <> 1 AND P.COMISION <> 0 THEN\n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\tP.COMISION\n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\tELSE \n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tCASE ISNULL(PC.PRIMA_NETA,0) WHEN 0 THEN \n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tCASE P.COMISION WHEN 0 THEN \n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tISNULL(CMAT.PRIMA_NETA,ISNULL(CMAT2.PRIMA_NETA,0)) \n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tELSE P.COMISION END \n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tELSE ROUND((100 * (PC.PRIMA_NETA/ CASE WHEN P.MONEDA <> 1 THEN ISNULL(ISNULL(CM1.TCAMBIO,CM.TCAMBIO),1) ELSE 1 END)) \n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t/ \n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tCASE WHEN ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA)=0 THEN P.PRIMA_NETA ELSE ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA) END,2) \n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tEND\n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\tEND)/100) * R.PRIMA_NETA)*(ISNULL(CASE R.STATUS\tWHEN 2 THEN CASE WHEN ISNULL(R.CAMBIO,1.00)>1.00 THEN R.CAMBIO ELSE ISNULL(CM1.TCAMBIO,CM.TCAMBIO) END WHEN 3 THEN CASE WHEN ISNULL(RP.CAMBIO,1.00)>1.00 THEN R.CAMBIO ELSE ISNULL(CM1.TCAMBIO,CM.TCAMBIO) END ELSE CASE WHEN ISNULL(R.CAMBIO,1.00)>1.00 THEN R.CAMBIO ELSE ISNULL(CM1.TCAMBIO,CM.TCAMBIO) END \n" +
            "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tEND, 1.00))) \n" +
            ",'commissionPercentage' =  0\n" +
            ",'dateIssue' =  FORMAT(p.FEC_EMISION,'yyyy-MM-dd')\n" +
            ",'dateReceived' =  FORMAT(r.FECHA,'yyyy-MM-dd')\n" +
            ",'dateShip' =  FORMAT(r.FECHA,'yyyy-MM-dd')\n" +
            ",'createDate' =  FORMAT(r.FECHA,'yyyy-MM-dd')\n" +
            ",'startDate' =  FORMAT(r.VIGENCIA_DE ,'yyyy-MM-dd')\n" +
            ",'endDate' =  FORMAT(r.VIGENCIA_A,'yyyy-MM-dd')\n" +
            ",'limitPaidDate' =  FORMAT(r.VENCIMIENTO,'yyyy-MM-dd')\n" +
            ",'liquidationNumber' = convert( varchar(100) , r.FOLIO_LIQ )\n" +
            ",'liquidationComments' =  ISNULL(rp.NOTA,'') --as comment\n" +
            ",'liquidationDate' =  FORMAT(rp.FEC_PAGO,'yyyy-MM-dd')\n" +
            ",'status' = CASE r.STATUS  WHEN 1 THEN 0\n" +
            "\t\t\tWHEN 2 THEN 1\n" +
            "\t\t\tWHEN 3 THEN 2\n" +
            "\t\t\tWHEN 4 THEN 3\n" +
            "\t\t\tWHEN 11 THEN 3\n" +
            "\t\t\tELSE 4 END\n" +
            "FROM SIOV2_179.dbo.RECIBOS r\n" +
            "LEFT JOIN SIOV2_179.dbo.RECIBOS_PAGOS rp ON r.FOLIO_PAGO = rp.FOLIO_PAGO\n" +
            "INNER JOIN SIOV2_179.dbo.POLIZAS p ON r.POLIZA = p.POLIZA AND r.SERIE = p.SERIE\n" +
            "LEFT JOIN SIOV2_179.dbo.POLIZAS_COMISIONES PC WITH (NOLOCK) ON PC.POLIZA=R.POLIZA AND PC.SERIE=1 AND PC.INCISO=1\n" +
            "INNER JOIN SIOV2_179.dbo.POLIZAS P1 WITH (NOLOCK) ON P1.POLIZA=P.POLIZA AND P1.SERIE=1\n" +
            "LEFT JOIN SIOV2_179.dbo.tCAMBIO CM WITH (NOLOCK) ON CM.CIA=9999 AND CM.MONEDA=P.MONEDA AND CM.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179.dbo.TCAMBIO where CIA=9999 AND MONEDA=CM.MONEDA AND FECHA<ISNULL(PC.FECHA,GETDATE()))\n" +
            "LEFT JOIN SIOV2_179.dbo.tCAMBIO CM1 WITH (NOLOCK) ON CM1.CIA=P.CIA AND CM1.MONEDA=P.MONEDA AND CM1.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179.dbo.TCAMBIO WHERE CIA=P.CIA AND MONEDA=P.MONEDA AND FECHA<ISNULL(PC.FECHA,GETDATE()))\n" +
            "LEFT JOIN SIOV2_179.dbo.POL_AUTOS PA2 WITH (NOLOCK) ON PA2.POLIZA=R.POLIZA AND PA2.SERIE=1 AND PA2.INCISO=1\n" +
            "LEFT JOIN SIOV2_179.dbo.COMISIONES_MAT CMAT WITH (NOLOCK) ON CMAT.CIA=P.CIA AND CMAT.TIPO=P.TIPO AND CMAT.RAMO=P.RAMO AND CMAT.AGENTE=P.AGENTE\n" +
            "LEFT JOIN SIOV2_179.dbo.COMISIONES_MAT CMAT2 WITH (NOLOCK) ON CMAT2.CIA=P.CIA AND CMAT2.TIPO=P.TIPO AND CMAT2.RAMO=P.RAMO AND CMAT2.AGENTE=''\t\n" +
            "WHERE p.STATUS IN (3,6)\n" +
            "and p.TIPO != 2\n" +
            "and p1.TIPO != 2\n" +
            "GROUP BY r.INDICE , r.POLIZA , r.FECHA, r.VIGENCIA_DE , r.VIGENCIA_A, r.VENCIMIENTO, r.FOLIO_LIQ, r.STATUS,   r.RECIBO, r.TOTALRECIBOS \n" +
            ", r.PRIMA_NETA, r.RECARGOS, r.DERECHO ,r.DESCUENTO,r.IVA , r.PRIMA_TOTAL, R.PRIMA_NETA,R.CAMBIO,p.NO_POLIZA,P.SERIE, P.COMISION\n" +
            ", P.MONEDA, p.FEC_EMISION,P.PRIMA_NETA,PC.PRIMA_NETA,CMAT.PRIMA_NETA,CMAT2.PRIMA_NETA,CM1.TCAMBIO,CM.TCAMBIO,PA2.PRIMA_NETA\n" +
            ",P1.PRIMA_NETA, rp.NOTA, rp.FEC_PAGO,RP.CAMBIO\n" +
            "ORDER BY r.INDICE ";

    public static final String SELECT_POLIZAS_PAGOS_RECIBOS = " SELECT  \n" +
            "'paymentIdMl' = r.FOLIO_PAGO\n" +
            ",'receiptIdMl' =  r.INDICE\n" +
            ",'idPaymentForm' =  ISNULL(fp.ID_PAYMENT_FORM,0)\n" +
            ",'idBank' =  ISNULL(b.ID_BANK,0)\n" +
            ",'paymentDate' =  FORMAT(FEC_PAGO,'yyyy-MM-dd')\n" +
            ",'reference' =  CASE WHEN ISNULL(DOCTO,'') = '' THEN 'NA' ELSE DOCTO END\n" +
            ",'executiveCompany' =  'SD'\n" +
            ",'amount' =    r.PRIMA_TOTAL\n" +
            ",'observations' =  REPLACE(REPLACE(REPLACE(rp.NOTA,CHAR(10),''),CHAR(13),''),CHAR(9),'') \n" +
            "FROM SIOV2_179.dbo.RECIBOS_PAGOS rp\n" +
            "INNER JOIN SIOV2_179.dbo.RECIBOS r ON r.folio_PAGO = rp.folio_PAGO\n" +
            "INNER JOIN SIOV2_179.dbo.POLIZAS p ON r.POLIZA = p.POLIZA AND r.SERIE = p.SERIE AND p.STATUS IN (3,6)\n" +
            "LEFT OUTER JOIN Proceso.dbo.tmpPaymentForm_SIO fp ON rp.FORPAG = fp.FORMPAG\n" +
            "LEFT OUTER JOIN Proceso.dbo.tmpBank_SIO b ON rp.BANCO = b.BANCO\n" +
            "where p.TIPO != 2\n" +
            "ORDER BY r.INDICE ";

    public static final String SELECT_POLIZAS_PAGOS_RECIBOS_FLOTILLA = """
            select *
            from Proceso.dbo.PAGOSML
            order by paymentIdMl 
            """;

    public static final String GMMGPO = " SELECT\n" +
            "'idLineBusiness'  = 1 " +
            ",'idSubLineBusiness' = 6" +
            " ,'insuredIdMl' = pv.INDICE \n" +
            ",'idWorkorderMl' =  p.POLIZA \n" +
            ",'policyNumber' =  p.NO_POLIZA\n" +
            ",'seniorityDate' =  FORMAT(pv.ANTIGUEDAD,'yyyy-MM-dd')\n" +
            ",'secondaryLastName' = case when pv.AP_MAT = '' then '-' else pv.AP_MAT END\n" +
            ",'primaryLastName' =  case when pv.AP_PAT  = '' then '-' else pv.AP_PAT END\n" +
            ",'categories' =  'CATEGORIA1'\n" +
            ",'accidentCoinsurance' = convert( varchar(50), pg.COASEGURO )\n" +
            ",'diseaseCoinsurance' = convert( varchar(50),  pg.COASEGURO )\n" +
            ",'accidentDeductible' = pg.DEDUCIBLE\n" +
            ",'diseaseDeductible' =  pg.DED_EXT\n" +
            ",'age' =  pv.EDAD\n" +
            ",'movementDate' =  FORMAT(pg.FECHA,'yyyy-MM-dd')\n" +
            ",'birthDate' = FORMAT(pv.FEC_NAC,'yyyy-MM-dd')\n" +
            ",'genderOptionId' =  CASE SEXO WHEN 0 THEN 5 WHEN 1 THEN 6 END\n" +
            ",'maternity' =  ''\n" +
            ",'name' =  pv.NOMBRES\n" +
            ",'subparagraph' = convert( varchar(100),  FAMILIA )\n" +
            ",'relationshipOptionId' =  CASE pv.PARENTESCO WHEN 1 THEN  43 WHEN 2 THEN 1 WHEN 3 THEN 2 else 509 END  \n" +
            ",'movementTypeOptionId' =   320\n" +
            ",'certificateNumber' = NULL\n" +
            ",'project'  = NULL\n" +
            ",'rfc'  = NULL\n" +
            ",'insuredAmount'  = NULL\n" +
            ",'healthyNewborn' = NULL\n" +
            ",'email' = null\n" +
            ",'placeStay' = null\n" +
            ",'employeeNumber' =  CASE WHEN ISNULL(pv.NOMINA,'') = '' THEN '0' ELSE pv.NOMINA END \n" +
            ",'certificateName' =   CASE WHEN ISNULL(CONVERT(VARCHAR(150),pv.CERTIFICADO),'') = '' THEN '1' END\n" +
            ",'phone' = ''\n" +
            "FROM SIOV2_179.dbo.POL_GM_ASEG pv\n" +
            "INNER JOIN SIOV2_179.dbo.POL_GM pg  ON pg.POLIZA = pv.POLIZA AND pg.SERIE = pv.SERIE AND pg.NO_PLAN = pv.NO_PLAN\n" +
            "INNER join SIOV2_179.dbo.POLIZAS p  ON pv.POLIZA = p.POLIZA AND  pv.SERIE = p.SERIE AND p.TIPO = 4 AND p.SERIE = 1\n" +
            "WHERE p.STATUS IN (3,6)\n" +
            "ORDER BY pv.INDICE, p.POLIZA ";

    public static final String GMMIND = " SELECT\n" +
            "'idLineBusiness'  = 1\n" +
            ",'idSubLineBusiness' = 5\n" +
            " ,'insuredIdMl' = pv.INDICE \n" +
            ",'idWorkorderMl' =  p.POLIZA \n" +
            ",'policyNumber' =  p.NO_POLIZA\n" +
            ",'seniorityDate' =  FORMAT(pv.ANTIGUEDAD,'yyyy-MM-dd')\n" +
            ",'secondaryLastName' = case when pv.AP_MAT = '' then '-' else pv.AP_MAT END\n" +
            ",'primaryLastName' =  pv.AP_PAT\n" +
            ",'curp' =  pg.SUMA_ASEGURADA \n" +
            ",'categories' =  'CATEGORIA1'\n" +
            ",'accidentCoinsurance' = convert( varchar(50), pg.COASEGURO )\n" +
            ",'diseaseCoinsurance' = convert( varchar(50),  pg.COASEGURO )\n" +
            ",'accidentDeductible' = pg.DEDUCIBLE\n" +
            ",'diseaseDeductible' =  pg.DED_EXT\n" +
            ",'age' =  pv.EDAD\n" +
            ",'movementDate' =  FORMAT(pg.FECHA,'yyyy-MM-dd')\n" +
            ",'birthDate' = FORMAT(pv.FEC_NAC,'yyyy-MM-dd')\n" +
            ",'genderOptionId' =  CASE SEXO WHEN 0 THEN 5 WHEN 1 THEN 6 END\n" +
            ",'maternity' =  ''\n" +
            ",'name' =  pv.NOMBRES\n" +
            ",'relationshipOptionId' =  CASE pv.PARENTESCO WHEN 1 THEN  43 WHEN 2 THEN 1 WHEN 3 THEN 2 else 509 END  \n" +
            ",'movementTypeOptionId' =   320\n" +
            ",'certificateNumber' = NULL\n" +
            ",'project'  = NULL\n" +
            ",'rfc'  = NULL\n" +
            ",'insuredAmount'  = NULL\n" +
            ",'healthyNewborn' = NULL\n" +
            "FROM SIOV2_179.dbo.POL_GM_ASEG pv\n" +
            "INNER JOIN SIOV2_179.dbo.POL_GM pg  ON pg.POLIZA = pv.POLIZA AND pg.SERIE = pv.SERIE AND pg.NO_PLAN = pv.NO_PLAN\n" +
            "INNER join SIOV2_179.dbo.POLIZAS p  ON pv.POLIZA = p.POLIZA AND  pv.SERIE = p.SERIE AND p.TIPO = 3 AND p.SERIE = 1\n" +
            "WHERE p.STATUS IN (3,6)\n" +
            "ORDER BY pv.INDICE, p.POLIZA ";

    public static final String DATOSVEHICULOFLOTILLA = """
            SELECT idLineBusiness  = 4
                        ,idSubLineBusiness = 36
                        ,vehicleIdMl = p.SERIE\s
                        ,idWorkorderMl =  p.POLIZA\s
                        ,policyNumber =  p.NO_POLIZA
                        ,commissionPercentage =  0
                        ,discountPercentage =  pa.desCUento
                        ,ivaPercentage =  p.IMPUESTO
                        ,surchargePercentage =  0
                        ,adaptations =  pa.ADAPTACION
                        ,preferredBeneficiary = pa.BENEFICIARIO
                        ,categories =  'Categoria1'
                        ,ciaLocationOptionId =  NULL
                        ,cKey =  ''
                        ,garageOptionId =   NULL
                        ,colorOptionId =  NULL --as color --pa.COLOR
                        ,commission =  0
                        ,email = '' -- as correo
                        ,description =  pa.DESCRIPCION
                        ,discount =  pa.DESCUENTO
                        ,specialEquipment =  pa.EQ_ESPECIAL
                        ,circulatingStateOptionId =  NULL\s
                        ,movementDate =  FORMAT(pa.FECHA,'yyyy-MM-dd')
                        ,shippingCosts =  pa.DERECHO
                        ,subparagraph = convert( varchar(100), pa.INCISO)
                        ,inspectionOptionId =  NULL
                        ,iva =  pa.IVA
                        ,brandOptionId =  NULL-- as marca
                        ,enrollment =  pa.PLACAS
                        ,model =  pa.MODELO
                        ,engine =  pa.MOTOR
                        ,employeeNumber =  '' --as NoEmpl
                        ,certificateName = pa.CONDUCTOR
                        ,economicNumber =  ''
                        ,occupants =  NULL
                        ,netPremium = pa.PRIMA_NETA
                        ,totalPremium = pa.PRIMA_TOTAL
                        ,project = ''
                        ,doors = NULL
                        ,surcharge = pa.RECARGOS
                        ,repuve =  ''
                        ,series = pa.NO_SERIE
                        ,locatorSeries =  ''
                        ,serviceOptionId = NULL
                        ,subtotal =  pa.PRIMA_TOTAL  - pa.IVA\s
                        ,insuredAmountAdaptations =  pa.MONTO_ADAP
                        ,insuredAmountSpecialEquipment =  pa.MONTO_EQ_ESP
                        ,insuredAmountVehicle =  pa.VALOR
                        ,insuredAmountOptionId =  NULL
                        ,phone =  '' -- as telefono
                        ,type =  ''
                        ,loadType =   ''
                        ,movementTypeOptionId = 320
                        ,tonnage = ''
                        ,transmissionOptionId =  NULL
                        ,vehicleUseOptionId =  NULL,
                        rights = NULL,
                        rightsReceipt1 = NULL,
                        rightsReceipt2 = NULL,
                        startDateSubparagraph = NULL,
                        ivaReceipt1 = NULL,
                        ivaReceipt2 = NULL,
                        netPremiumReceipt1 = NULL,
                        netPremiumReceipt2 = NULL,
                        totalPremiumReceipt1 = NULL,
                        totalPremiumReceipt2 = NULL,
                        surchargeReceipt1 = NULL,
                        surchargeReceipt2 = NULL,
                        totalReceipts = NULL
                        FROM SIOV2_179.dbo.POL_AUTOS pa\s
                        INNER join SIOV2_179.dbo.POLIZAS p  ON pa.POLIZA = p.POLIZA AND p.TIPO = 2  AND pa.SERIE = p.SERIE AND p.serie = 1
                        WHERE p.STATUS IN (3,6)
                        ORDER BY  p.POLIZA, p.SERIE 
            """;

    public static final String DATOSVEHICULO = "SELECT \"idLineBusiness\"  = 4\n" +
            ",\"idSubLineBusiness\" = 33\n" +
            ",\"vehicleIdMl\" =  p.SERIE \n" +
            ",\"idWorkorderMl\" = p.POLIZA \n" +
            ",\"policyNumber\" = p.NO_POLIZA\n" +
            ",\"adaptations\" = pa.ADAPTACION\n" +
            ",\"preferredBeneficiary\" = pa.BENEFICIARIO\n" +
            ",\"categories\" =  'Categoria1'\n" +
            ",\"ciaLocationOptionId\" =  NULL\n" +
            ",\"cKey\" =  ''\n" +
            ",\"garageOptionId\" =   NULL\n" +
            ",\"colorOptionId\" =  NULL\n" +
            ",\"email\" =  '' --as correo\n" +
            ",\"description\" =  pa.DESCRIPCION\n" +
            ",\"specialEquipment\" =  pa.EQ_ESPECIAL\n" +
            ",\"circulatingStateOptionId\" = NULL\n" +
            ",\"movementDate\" =  FORMAT(pa.FECHA,'yyyy-MM-dd')\n" +
            ",\"inspectionOptionId\" =  NULL\n" +
            ",\"brandOptionId\" =  '' -- as marca\n" +
            ",\"enrollment\" =  pa.PLACAS\n" +
            ",\"model\" =  pa.MODELO\n" +
            ",\"engine\" =  pa.MOTOR\n" +
            ",\"employeeNumber\" =  '' -- as NoEmpleado\n" +
            ",\"certificateName\" =  pa.CONDUCTOR\n" +
            ",\"economicNumber\" =  ''\n" +
            ",\"occupants\" = NULL\n" +
            ",\"project\" = ''\n" +
            ",\"doors\" =  NULL\t\n" +
            ",\"repuve\" =  ''\n" +
            ",\"series\" = pa.NO_SERIE\n" +
            ",\"locatorSeries\" =  ''\n" +
            ",\"serviceOptionId\" =  NULL\n" +
            ",\"insuredAmountAdaptations\" =  pa.MONTO_ADAP\n" +
            ",\"insuredAmountSpecialEquipment\" =  pa.MONTO_EQ_ESP\n" +
            ",\"insuredAmountVehicle\" =  pa.VALOR\n" +
            ",\"insuredAmountOptionId\" = NULL\n" +
            ",\"phone\" = '' -- as telefono\n" +
            ",\"type\" = ''\n" +
            ",\"loadType\" = ''\n" +
            ",\"movementTypeOptionId\" = 320\n" +
            ",\"tonnage\" =  ''\n" +
            ",\"transmissionOptionId\" = NULL\n" +
            ",\"vehicleUseOptionId\" =  NULL\n" +
            "FROM SIOV2_179.dbo.POL_AUTOS pa \n" +
            "INNER join SIOV2_179.dbo.POLIZAS p  ON pa.POLIZA = p.POLIZA AND p.TIPO = 1  AND pa.SERIE = p.SERIE AND p.serie = 1 " +
            "WHERE p.STATUS IN (3,6)\n" +
            "ORDER BY  p.POLIZA, p.SERIE ";

    public static final String OCUPANTES = "SELECT \"driverIdMl\" =  p.SERIE \n" +
            ", \"idWorkorderMl\" =  p.POLIZA \n" +
            ", \"policyNumber\" =  p.NO_POLIZA\n" +
            ",\"street\" =  ''\n" +
            ",\"outdoorNumber\" =  ''\n" +
            ",\"interiorNumber\" =  ''\n" +
            ",\"zipCode\" =  ''\n" +
            ",\"colony\" = ''\n" +
            ",\"town\" =  ''\n" +
            ",\"city\" =  ''\n" +
            ",\"country\" =  ''\n" +
            ",\"Tipo de dirección\" =  ''\n" +
            ",\"usualDriver\" =  pa.CONDUCTOR\n" +
            ",\"movementTypeOptionId\" =  320\n" +
            ",\"movementDate\" =  FORMAT(pa.FECHA, 'dd/MM/yyyy')\n" +
            ",\"netPremium\" =  pa.PRIMA_NETA\n" +
            ",\"surcharge\" =  pa.RECARGOS\n" +
            ",\"surchargePercentage\" =  0\n" +
            ",\"shippingCosts\" =  pa.DERECHO\n" +
            ",\"discount\" =  pa.DESCUENTO\n" +
            ",\"discountPercentage\" = 0 \n" +
            ",\"subtotal\" = 0 \n" +
            ",\"iva\" = p.IVA  --\t\t\t\n" +
            ",\"ivaPercentage\" =  0\n" +
            ",\"totalPremium\" =  pa.PRIMA_TOTAL\n" +
            ",\"commission\" =  0\n" +
            ",\"commissionPercentage\" =  0\n" +
            "FROM SIOV2_179.dbo.POL_AUTOS pa \n" +
            "INNER join SIOV2_179.dbo.POLIZAS p  ON pa.POLIZA = p.POLIZA AND pa.SERIE = p.SERIE\n" +
            "WHERE p.STATUS IN (3,6) \n" +
            "ORDER BY  p.POLIZA, p.SERIE ";

    public static final String VIDAGPO = "SELECT  \"insuredIdMl\" = pv1.INCISO \n" +
            ",\"idWorkorderMl\" =  p.POLIZA /*SEGURO*/--, r.ID_RAMOKERNO,r.ID_SUBRAMOKERNO\n" +
            ",\"policyNumber\" =  p.NO_POLIZA\n" +
            ",\"seniorityDate\" =  FORMAT(p.VIGENCIA_DE ,'dd/MM/yyyy') \n" +
            ",\"secondaryLastName\" =  ''\n" +
            ",\"primaryLastName\" = ''\n" +
            ",\"curp\" =  ''-- as curp\n" +
            ",\"categories\" =  'CAt1'\n" +
            ",\"email\" = ''\n" +
            ",\"age\" =  SIOV2_179.dbo.FN_LA_EDAD2(pv.FEC_NAC,GETDATE())\n" +
            ",\"movementDate\" =  FORMAT(pv.FECHA,'dd/MM/yyyy')\n" +
            ",\"birthDate\" = FORMAT(pv.FEC_NAC,'dd/MM/yyyy') \n" +
            ",\"genderOptionId\" = CASE SEXO WHEN 0 THEN 5 WHEN 1 THEN 6 END\n" +
            ",\"name\" =  pv.NOMBRE\n" +
            ",\"certificateNumber\" = pv.LINEA\n" +
            ",\"relationshipOptionId\" = CASE pv.PARENTESCO WHEN 0 THEN 43 WHEN 3 THEN 4 WHEN 5 THEN 3 ELSE pv.PARENTESCO  END \n" +
            ",\"project\" =  ''-- as project \n" +
            ",\"rfc\" = 'XAXX010101000' \n" +
            ",\"insuredAmount\" =  pv1.SUMA_ASEG \n" +
            ",\"movementTypeOptionId\" =  320 \n" +
            "\tFROM SIOV2_179.dbo.POLIZAS p \n" +
            "\tINNER JOIN SIOV2_179.dbo.POL_VIDA pv1 ON  PV1.POLIZA=P.POLIZA AND PV1.SERIE=P.SERIE\n" +
            "\tINNER JOIN SIOV2_179.dbo.POL_VIDA_BEN pv ON  p.POLIZA = pv.POLIZA AND p.SERIE  = pv.SERIE AND p.serie = 1" +
            "\tWHERE p.STATUS IN (3,6) AND p.TIPO = 6\n" +
            "\tORDER BY pv1.INCISO, p.POLIZA ";

    public static final String VIDAIND = "SELECT 'idLineBusiness'  = 5\n" +
            ",'idSubLineBusiness' = 40\n" +
            ", 'insuredIdMl' = pv1.INCISO \n" +
            ",'idWorkorderMl' =  p.POLIZA \n" +
            ",'policyNumber' =  p.NO_POLIZA\n" +
            ",'seniorityDate' =  FORMAT(p.VIGENCIA_DE ,'yyyy-MM-dd') \n" +
            ",'secondaryLastName' =  ''\n" +
            ",'primaryLastName' = ''\n" +
            ",'curp' =  ''-- as curp\n" +
            ",'categories' =  'CAt1'\n" +
            ",'email' = ''\n" +
            ",'age' = case when  SIOV2_179.dbo.FN_LA_EDAD2(pv.FEC_NAC,GETDATE()) = 0 then NULL else SIOV2_179.dbo.FN_LA_EDAD2(pv.FEC_NAC,GETDATE()) end\n" +
            ",'movementDate' =  FORMAT(pv.FECHA,'yyyy-MM-dd')\n" +
            ",'birthDate' = FORMAT(pv.FEC_NAC,'yyyy-MM-dd') \n" +
            ",'genderOptionId' = CASE SEXO WHEN 0 THEN 5 WHEN 1 THEN 6 END\n" +
            ",'name' =  pv.NOMBRE\n" +
            ",'certificateNumber' = convert( varchar(50), pv.LINEA)\n" +
            ",'relationshipOptionId' = CASE pv.PARENTESCO WHEN 0 THEN 43 WHEN 3 THEN 4 WHEN 5 THEN 3 ELSE pv.PARENTESCO  END \n" +
            ",'project' =  ''-- as project \n" +
            ",'rfc' = 'XAXX010101000' \n" +
            ",'insuredAmount' =  pv1.SUMA_ASEG \n" +
            ",'movementTypeOptionId' =  320 \n" +
            "\tFROM SIOV2_179.dbo.POLIZAS p \n" +
            "\tINNER JOIN SIOV2_179.dbo.POL_VIDA pv1 ON  PV1.POLIZA=P.POLIZA AND PV1.SERIE=P.SERIE\n" +
            "\tINNER JOIN SIOV2_179.dbo.POL_VIDA_BEN pv ON  p.POLIZA = pv.POLIZA AND p.SERIE  = pv.SERIE\n" +
            "\tWHERE p.STATUS IN (3,6) AND p.TIPO = 5 AND p.SERIE = 1\n" +
            "\tORDER BY pv1.INCISO, p.POLIZA ";

    public static final String FIANZAS = """
               SELECT DISTINCT
                              'workorderIdMl'                         = p.POLIZA
                              ,'areaId'                                 = 2
                              ,'lineBusinessId'                        = RAM.ID_RAMOKERNO
                              ,'subLineBusinessId'                     = RAM.ID_SUBRAMOKERNO
                              ,'documentNumber'                         = p.NO_POLIZA
                              ,'renewable'                             = p.RENOVABLE
                              ,'customerId'                             = CL.CUSTOMER_ID
                              ,'addressId'                             = 1
                              ,'insurerId'                             = c.ID_INSURER
                              ,'agentId'                                 = AGS.ID_AGENT
                              ,'executiveId'                             = 475
                              ,'startDate'                            = FORMAT(p.VIGENCIA_DE ,'yyyy-MM-dd')
                              ,'endDate'                                 = FORMAT(p.VIGENCIA_A ,'yyyy-MM-dd')
                              ,'seniorityDate'                        = FORMAT(p.VIGENCIA_DE ,'yyyy-MM-dd')
                              ,'renovationNumber'                     = 1
                              ,'currencyTypeId'                         = CASE p.MONEDA WHEN 1 THEN 3 WHEN 2 THEN 1 ELSE p.MONEDA END
                              ,'exchangeRate'                         = CASE p.MONEDA WHEN 1 THEN 1 ELSE  RC.CAMBIO END\s
                              ,'paymentSpanId'                         = tps.ID_PAYMENT_SPAN
                              ,'sellerId'                             = te.ID
                              ,'productionPercentage'                    = 100
                              ,'catSponsorId'                            = NULL
                              ,'reference'                            = 'MIGRACION MTY'
                              ,'reference2'                             = p.POL_RENOVO
                              ,'reference3'                             = CONVERT( varchar(50), ts.ID )
                              ,'groupId'                              = isnull(ID_GROUPER, 39119)
                              ,'subGroupId'                             = NULL
                              ,'subSubGroupId'                         = NULL
                              ,'concept'                                = p.ETIQUETA
                              ,'otFolio'                                 = ''
                              ,'catAttentionStructureId'                 = RAM.idLinea
                              ,'catOfficeId'                             = 1
                              ,'observations'                          = p.NOTAS
                              ,'netPremium'                             = CONVERT( decimal(12,2) ,ISNULL(PA.PRIMA_NETA,P.PRIMA_NETA),3)
                              ,'policyRights'                         = 0
                              ,'policyRightsPercentage'                 = 0
                              ,'surcharge'                            = CASE WHEN P.TIPO=2 THEN CONVERT(  decimal(12,2) ,ISNULL(PA.RECARGOS,P.RECARGOS),3) ELSE CONVERT( decimal(12,2),P.RECARGOS,3) END
                              ,'surchargePercentage'                    = 0
                              ,'shippingCost'                            = CASE WHEN P.TIPO=2 THEN CONVERT(  decimal(12,2) ,ISNULL(PA.DERECHO,P.DERECHO),3) ELSE CONVERT( decimal(12,2) ,P.DERECHO,3) END
                              ,'futures'                                = 0
                              ,'discount'                             = p.DESCUENTO
                              ,'discountPercentage'                     = 0
                              ,'administrationCost'                    = 0
                              ,'commissionMaquilaPercentage'             = 0
                              ,'commissionMaquilaAmount'                 = 0
                              ,'maquilaCost'                             = 0
                              ,'subtotal'                             = CASE WHEN P.TIPO=2 THEN CONVERT(VARCHAR(30),ISNULL(PA.PRIMA_TOTAL,P.PRIMA_TOTAL),3) ELSE CONVERT(VARCHAR(30),P.PRIMA_TOTAL,3) END - p.IVA
                              ,'iva'                                     = CASE WHEN P.TIPO=2 THEN CONVERT( decimal(12,2) ,ISNULL(PA.IVA,P.IVA),3) ELSE CONVERT( decimal(12,2) ,P.IVA,3) END
                              ,'ivaPercentage'                         = p.IMPUESTO
                              ,'totalPremium'                            = CASE WHEN P.TIPO=2 THEN CONVERT( decimal(12,2) ,ISNULL(PA.PRIMA_TOTAL,P.PRIMA_TOTAL),3) ELSE CONVERT( decimal(12,2) ,P.PRIMA_TOTAL,3) END
                              ,'commission'                            = 0
                              ,'commissionPercentage'                 = CASE ISNULL(PCOM.PRIMA_NETA,0) WHEN 0 THEN CASE P.COMISION WHEN 0 THEN ISNULL(CMAT.PRIMA_NETA,ISNULL(CMAT2.PRIMA_NETA,0)) ELSE P.COMISION END ELSE     CASE ISNULL(ISNULL(PA.PRIMA_NETA,P.PRIMA_NETA),0) WHEN 0 THEN 0 ELSE ROUND(((100 * (PCOM.PRIMA_NETA/CASE WHEN P1.MONEDA <> 1 THEN ISNULL(ISNULL(TC1.TCAMBIO,TC2.TCAMBIO),1) ELSE 1 END))/CASE WHEN ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA)=0 THEN 1 ELSE ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA) END),2) END END
                              ,'dateCapture'                             = FORMAT(p.FEC_REGISTRO,'yyyy-MM-dd')
                              ,'dateIssue'                             = FORMAT(p.FEC_EMISION,'yyyy-MM-dd')
                              ,'dateReceived'                         = FORMAT(p.FECHA,'yyyy-MM-dd')
                              ,'dateShip'                                = FORMAT(p.FECHA,'yyyy-MM-dd')
                              ,'folio'                                = convert( varchar(100), p.SERIE)
                              ,'status'                                 = 'ACTIVO'
                              ,'createUser'                             = tep.ID
                           FROM  SIOV2_179..POLIZAS P WITH(NOLOCK)
            
                              INNER JOIN Proceso.dbo.tmpisurer_sioF C WITH(NOLOCK) ON C.CIA=P.CIA
                              INNER JOIN Proceso.dbo.tmpcustomer_sioF CL WITH(NOLOCK) ON CL.CLIENTE=P.CLIENTE
                              INNER JOIN SIOV2_179..GRUPOS_DET_SIOV3 GD3 WITH(NOLOCK) ON GD3.POLIZA=P.POLIZA AND GD3.STATUS=1
                              INNER JOIN SIOV2_179..GRUPOS_SIOV3 G3 WITH(NOLOCK) ON G3.GRUPO=GD3.GRUPO AND G3.AGENTE=1 AND G3.STATUS=1
            
                              inner JOIN SIOV2_179..EJECUTIVOS E WITH(NOLOCK) ON E.EJECUTIVO=G3.EJECUTIVO
                              LEFT JOIN SIOV2_179..EJECUTIVOS E2 WITH(NOLOCK) ON E2.EJECUTIVO=P.EJECUTIVO AND E2.STATUS=1
                              INNER JOIN SIOV2_179..RAMO R WITH(NOLOCK) ON R.RAMO=P.RAMO
                              INNER JOIN Proceso.dbo.tmpagent_sioF AGS WITH(NOLOCK) ON AGS.id_CIA=C.CIA AND AGS.AGENT_key=P.AGENTE
                              INNER JOIN Proceso.dbo.RAMO RAM WITH(NOLOCK) ON RAM.ID_SUBRAMO=P.RAMO  AND RAM.ID_RAMO = P.TIPO
                              INNER JOIN SIOV2_179..MONEDA M WITH(NOLOCK) ON M.MONEDA=P.MONEDA
                              INNER JOIN Proceso.dbo.tmpPaymentSpan_SIO tps ON p.FORPAG = tps.FORMPAG
                              INNER JOIN SIOV2_179..FORCOB FC WITH(NOLOCK) ON FC.FORCOB=P.CAT
                              LEFT JOIN SIOV2_179..POLIZAS P1 WITH(NOLOCK) ON P1.POLIZA=P.POLIZA AND P1.SERIE=1
                              LEFT JOIN SIOV2_179..POL_AUTOS PA WITH(NOLOCK) ON PA.POLIZA=P.POLIZA AND PA.SERIE=P.SERIE
                              LEFT JOIN SIOV2_179..POL_AUTOS PA2 WITH(NOLOCK) ON PA2.POLIZA=P.POLIZA AND PA2.SERIE=1 AND PA2.INCISO=1
                              LEFT JOIN SIOV2_179..POL_AUTOS PA1 WITH(NOLOCK) ON PA1.POLIZA=P.POLIZA AND PA1.INCISO=PA.INCISO AND PA1.SERIE=(SELECT MAX(SERIE) FROM SIOV2_179..POL_AUTOS WHERE POLIZA=P.POLIZA AND STATUS=1)
                              LEFT JOIN SIOV2_179..RECIBOS RC WITH(NOLOCK) ON RC.POLIZA=P.POLIZA AND RC.SERIE=P.SERIE AND RC.RECIBO=1 AND RC.INCISO=(SELECT MIN(INCISO) FROM SIOV2_179..RECIBOS WHERE POLIZA=RC.POLIZA AND SERIE=RC.SERIE AND RECIBO=1)
                              LEFT JOIN SIOV2_179..POLIZAS_COMISIONES PCOM WITH(NOLOCK) ON PCOM.POLIZA=P.POLIZA AND PCOM.SERIE=1 AND PCOM.INCISO=1
                              LEFT JOIN SIOV2_179..tCAMBIO TC1 WITH(NOLOCK) ON TC1.CIA=P.CIA AND TC1.MONEDA=P.MONEDA AND TC1.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179..TCAMBIO WHERE CIA=P.CIA AND MONEDA=P.MONEDA AND FECHA<ISNULL(PCOM.FECHA,GETDATE()))
                              LEFT JOIN SIOV2_179..tCAMBIO TC2 WITH(NOLOCK) ON TC2.CIA=9999  AND TC2.MONEDA=P.MONEDA AND TC2.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179..TCAMBIO where CIA=9999  AND MONEDA=P.MONEDA AND FECHA<ISNULL(PCOM.FECHA,GETDATE()))
                              INNER JOIN SIOV2_179..SOCIOS S WITH(NOLOCK) ON S.SOCIO>0
                              LEFT JOIN SIOV2_179..COMISIONES_MAT CMAT WITH(NOLOCK) ON CMAT.CIA=P.CIA AND CMAT.TIPO=P.TIPO AND CMAT.RAMO=P.RAMO AND CMAT.AGENTE=P.AGENTE
                              LEFT JOIN SIOV2_179..COMISIONES_MAT CMAT2 WITH(NOLOCK) ON CMAT2.CIA=P.CIA AND CMAT2.TIPO=P.TIPO AND CMAT2.RAMO=P.RAMO AND CMAT2.AGENTE=''
                              LEFT JOIN SIOV2_179..GRUPOS_SIOV3 G31 WITH(NOLOCK) ON G31.GRUPO=(SELECT TOP 1 IGDS.GRUPO
                                      FROM SIOV2_179..GRUPOS_DET_SIOV3 IGDS WITH(NOLOCK)
                                      INNER JOIN SIOV2_179..GRUPOS_SIOV3 IGS WITH(NOLOCK) ON IGS.GRUPO=IGDS.GRUPO AND IGS.AGENTE=0 AND IGS.STATUS=1
                                      WHERE IGDS.POLIZA=P.POLIZA AND IGDS.STATUS=1)
                              INNER JOIN Proceso.dbo.tmpseller_sioF te ON te.CLIENTE = G3.EJECUTIVO
                              INNER JOIN Proceso.dbo.tmpejecutivo_sio ts ON p.EJECUTIVO = ts.EJECUTIVO
                              INNER JOIN Proceso.dbo.tmpejecutivo_sio tep ON p.PASS_CREACION  = tep.EJECUTIVO
                              LEFT JOIN PROCESO.DBO.tmpgrupo_sio tgs2 ON G31.GRUPO = tgs2.GRUPO
                                  LEFT OUTER JOIN SIOV2_179..vVendedoresAER v   WITH(NOLOCK) ON  G3.GRUPO  = v.GRUPO
            
                               WHERE P.STATUS IN(3,6)
                               AND P.SERIE = 2
                           AND P.TIPO = 8
                           and p.FEC_EMISION is not null\s
                               group by P.POLIZA ,P.SERIE,P1.NO_POLIZA,P.ETIQUETA,P.CLIENTE,CL.CUSTOMER_ID, P.NOTAS,RC.CAMBIO
                                  ,P.SERIE,P.ENDOSO,P.STATUS, P.CAT, P.TIPO, P.RENOVABLE, p.DESCUENTO, P.IMPUESTO, P.FECHA
                                  , RAM.ID_RAMOKERNO    ,RAM.ID_SUBRAMOKERNO, RAM.idLinea
                                  ,P.AGENTE,C.ID_INSURER
                                  ,G3.NOMBRE,P.VIGENCIA_DE,P.VIGENCIA_A, P.PRIMA_NETA,P.MONEDA,P.PRIMA_NETA,PA.PRIMA_NETA,
                                  P.DERECHO,PA.DERECHO,p.recargos,pA.recargos,p.iva,pA.iva,p.prima_total,pA.prima_total,P.COMISION,P.FEC_CREACION--, E4.NOMBRE
                                  , M.ABREVIA
                                  ,p1.status,CL.CLIENTE,P.FEC_REGISTRO,P.FEC_EMISION,p.NO_POLIZA
                                  ,P.POL_RENOVO, RC.STATUS,RC.PRIMA_TOTAL
                                  ,PA.PRIMA_NETA, PA.INCISO, PA.MODELO, PA.DESCRIPCION, PA.CONDUCTOR, PA.NO_SERIE, PA.REFERENCIA1, P.SE_RENOVO,
                                  PA1.PRIMA_NETA, PA1.INCISO, PA1.MODELO, PA1.DESCRIPCION, PA1.CONDUCTOR, PA1.NO_SERIE, PA1.REFERENCIA1,  P1.RENOVABLE, FC.DESCRIPCION, P.ENDOSOID
                                  , CMAT.PRIMA_NETA, CMAT2.PRIMA_NETA,
                                  PCOM.PRIMA_NETA,P1.TIPO,P1.MONEDA,RC.PRIMA_NETA,PA2.PRIMA_NETA,P1.PRIMA_NETA
                                  , v.st_negocio, v.st_oficina
                              ,G31.NOMBRE ,TC1.TCAMBIO,TC2.TCAMBIO,P1.DESCUENTO
                              , tps.ID_PAYMENT_SPAN, ts.ID, tep.ID, te.ID, ID_GROUPER, AGS.ID_AGENT ORDER BY P.POLIZA 
     """;



    public static final String RECIBOSINCISOSAGRUPADO = """
            SELECT "endorsementIdMl" = r.INCISO 
            ,"idWorkorderMl" =  r.POLIZA 
            ,"policyNumber" = p.NO_POLIZA
            ,"companyName" = ''
            ,"externalNumber" = convert( varchar(100), r.RECIBO )
            ,"serie" =  REPLACE( CONCAT('''',r.RECIBO,'/',r.TOTALRECIBOS ), CHAR(39) ,'' )  
            ,"netPremium" =  SUM(r.PRIMA_NETA)
            ,"rightsPolicy" = 0
            ,"surcharge" =  SUM(r.RECARGOS)
            ,"futures" =  0
            ,"administrationCosts" =  0
            ,"maquilaCost" = 0
            ,"shippingCost" =  SUM(r.DERECHO) 
            ,"discount" = SUM(r.DESCUENTO)
            ,"iva" = SUM(r.IVA )
            ,"totalPremium" =  SUM(r.PRIMA_TOTAL) 
            ,"commission" = 
            (((( CASE WHEN P.SERIE <> 1 AND P.COMISION <> 0 THEN
                                                                P.COMISION
                                                                ELSE 
                                                                        CASE ISNULL(PC.PRIMA_NETA,0) WHEN 0 THEN 
                                                                                    CASE P.COMISION WHEN 0 THEN 
                                                                                    ISNULL(CMAT.PRIMA_NETA,ISNULL(CMAT2.PRIMA_NETA,0)) 
                                                                                    ELSE P.COMISION END 
                                                                        ELSE ROUND((100 * (PC.PRIMA_NETA/ CASE WHEN P.MONEDA <> 1 THEN ISNULL(ISNULL(CM1.TCAMBIO,CM.TCAMBIO),1) ELSE 1 END))\s
                                                                        / 
                                                                        CASE WHEN ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA)=0 THEN P.PRIMA_NETA ELSE ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA) END,2)\s
                                                                        END
                                                                    END)/100) * R.PRIMA_NETA)*(ISNULL(CASE R.STATUS    WHEN 2 THEN CASE WHEN ISNULL(R.CAMBIO,1.00)>1.00 THEN R.CAMBIO ELSE ISNULL(CM1.TCAMBIO,CM.TCAMBIO) END WHEN 3 THEN CASE WHEN ISNULL(RP.CAMBIO,1.00)>1.00 THEN R.CAMBIO ELSE ISNULL(CM1.TCAMBIO,CM.TCAMBIO) END ELSE CASE WHEN ISNULL(R.CAMBIO,1.00)>1.00 THEN R.CAMBIO ELSE ISNULL(CM1.TCAMBIO,CM.TCAMBIO) END\s
                                                                        END, 1.00))) 
            ,"commissionPercentage" =  0
            ,"dateIssue" =  FORMAT(MIN(p.FEC_EMISION),'yyyy-MM-dd')
            ,"dateReceived" =  FORMAT(MIN(r.FECHA),'yyyy-MM-dd')
            ,"dateShip" =  FORMAT(MIN(r.FECHA),'yyyy-MM-dd')
            ,"createDate" =  FORMAT(r.FECHA,'yyyy-MM-dd')
            ,"startDate" =  FORMAT(MIN(r.VIGENCIA_DE) ,'yyyy-MM-dd')
            ,"endDate" =  FORMAT(MIN(r.VIGENCIA_A),'yyyy-MM-dd')
            ,"limitPaidDate" =  FORMAT(MIN(r.VENCIMIENTO),'yyyy-MM-dd')
            ,"liquidationNumber" = NULL --r.FOLIO_LIQ
            ,"liquidationComments" = ''-- ISNULL(rp.NOTA,'') --as comment
            ,"liquidationDate" =  NULL--FORMAT(rp.FEC_PAGO,'yyyy-MM-dd')
            ,"status" = CASE r.STATUS  WHEN 1 THEN 0
                        WHEN 2 THEN 1
                        WHEN 3 THEN 2
                        WHEN 4 THEN 3
                        WHEN 11 THEN 3
                        ELSE 4 END
            --,r.*
            FROM SIOV2_179.dbo.RECIBOS r
            LEFT JOIN SIOV2_179.dbo.RECIBOS_PAGOS rp ON r.FOLIO_PAGO = rp.FOLIO_PAGO
            INNER JOIN SIOV2_179.dbo.POLIZAS p ON r.POLIZA = p.POLIZA AND r.SERIE = p.SERIE AND p.TIPO = 2
            LEFT JOIN SIOV2_179.dbo.POLIZAS_COMISIONES PC WITH (NOLOCK) ON PC.POLIZA=R.POLIZA AND PC.SERIE=1 AND PC.INCISO=1
            --LEFT JOIN POL_AUTOS PA WITH (NOLOCK) ON PA.POLIZA=Rc.POLIZA AND PA.INCISO=Rc.INCISO  AND PA.STATUS=1 --AND PA.SERIE=Rc.SERIE\s
            INNER JOIN SIOV2_179.dbo.POLIZAS P1 WITH (NOLOCK) ON P1.POLIZA=P.POLIZA AND P1.SERIE=1 AND P1.STATUS IN (3,6)
            LEFT JOIN SIOV2_179.dbo.tCAMBIO CM WITH (NOLOCK) ON CM.CIA=9999 AND CM.MONEDA=P.MONEDA AND CM.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179.dbo.TCAMBIO where CIA=9999 AND MONEDA=CM.MONEDA AND FECHA<ISNULL(PC.FECHA,GETDATE()))
            LEFT JOIN SIOV2_179.dbo.tCAMBIO CM1 WITH (NOLOCK) ON CM1.CIA=P.CIA AND CM1.MONEDA=P.MONEDA AND CM1.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179.dbo.TCAMBIO WHERE CIA=P.CIA AND MONEDA=P.MONEDA AND FECHA<ISNULL(PC.FECHA,GETDATE()))
            LEFT JOIN SIOV2_179.dbo.POL_AUTOS PA2 WITH (NOLOCK) ON PA2.POLIZA=R.POLIZA AND PA2.SERIE=1 AND PA2.INCISO=1
            LEFT JOIN SIOV2_179.dbo.COMISIONES_MAT CMAT WITH (NOLOCK) ON CMAT.CIA=P.CIA AND CMAT.TIPO=P.TIPO AND CMAT.RAMO=P.RAMO AND CMAT.AGENTE=P.AGENTE
            LEFT JOIN SIOV2_179.dbo.COMISIONES_MAT CMAT2 WITH (NOLOCK) ON CMAT2.CIA=P.CIA AND CMAT2.TIPO=P.TIPO AND CMAT2.RAMO=P.RAMO AND CMAT2.AGENTE=''   \s
            GROUP BY r.INCISO , r.POLIZA , r.FECHA, r.VIGENCIA_DE , r.VIGENCIA_A, r.VENCIMIENTO, r.FOLIO_LIQ, r.STATUS,   r.RECIBO, r.TOTALRECIBOS\s
            , r.PRIMA_NETA, r.RECARGOS, r.DERECHO ,r.DESCUENTO,r.IVA , r.PRIMA_TOTAL, R.PRIMA_NETA,R.CAMBIO,p.NO_POLIZA,P.SERIE, P.COMISION
            , P.MONEDA, p.FEC_EMISION,P.PRIMA_NETA,PC.PRIMA_NETA,CMAT.PRIMA_NETA,CMAT2.PRIMA_NETA,CM1.TCAMBIO,CM.TCAMBIO,PA2.PRIMA_NETA
            ,P1.PRIMA_NETA, rp.NOTA, rp.FEC_PAGO,RP.CAMBIO
            ORDER BY r.POLIZA, r.INCISO 
            """;

    public static final String LOGBOOK = """
             SELECT  DISTINCT
                        'title'						=	''
                        ,'comment'					=	CONCAT(LOG_TX,' ', ej.NOMBRE)
                        ,'event'					=	'SIO'
                        ,'icon'						=	'fa fa-circle'
                        ,'identifier'				=	CONCAT('WO: ',p.POLIZA)
                        ,'createUser'				=	e.ID
                        ,'createDate'				=	GETDATE()
                        ,'typeEvent'				=	'WO'
                        ,'idReferenceTypeEvent'		= GENERAL
                        ,'keyS3'					= ''
                        ,'bucket'					= ''
                        ,'identifierType'			= 'WO'
                        ,'identifierId'				= p.POLIZA
                        ,'sourceMl'					= 'SIO'
                        ,'workOrderIdMl'			= p.POLIZA
                        FROM SIOV2_179.dbo.LOG_SIO l
                        INNER JOIN SIOV2_179.dbo.POLIZAS p ON p.POLIZA = l.POLIZA AND p.tipo = 1
                        INNER JOIN Proceso.dbo.tmpcustomer_sioF tc ON tc.CLIENTE = p.CLIENTE
                        INNER JOIN Proceso.dbo.tmpejecutivo_sio e ON l.PASSPORT = e.EJECUTIVO
                        INNER JOIN SIOV2_179.dbo.EJECUTIVOS ej ON e.EJECUTIVO = ej.EJECUTIVO AND ej.EJECUTIVO <> 0
                        WHERE l.TIPO = 0
                        AND GENERAL = 0
                        AND p.STATUS IN (3,6)
                        ORDER by p.POLIZA 
            """;

    public static final String LOGBOOKFALTANTE = """
            SELECT *
            FROM Proceso.dbo.BOOKLOG
            order by workOrderIdMl 
            """;


    public static final String LOGBOOKRECIBOS = """
            
            SELECT  DISTINCT
                                    'title'                        =    ''
                                    ,'comment'                    =    CONCAT(LOG_TX,' ', ej.NOMBRE)
                                    ,'event'                    =    'SIO'
                                    ,'icon'                        =    'fa fa-circle'
                                    ,'identifier'                =    CONCAT('RECEIPT: ',GENERAL)
                                    ,'createUser'                =    e.ID
                                    ,'createDate'                =    GETDATE()
                                    ,'typeEvent'                =    'RECEIPT'
                                    ,'idReferenceTypeEvent'        = GENERAL
                                    ,'keyS3'                    = ''
                                    ,'bucket'                    = ''
                                    ,'identifierType'            = 'RECEIPT'
                                    ,'identifierId'                = 0
                                    ,'sourceMl'                    = 'SIO'
                                    ,'workOrderIdMl'            = GENERAL
                                    FROM SIOV2_179.dbo.LOG_SIO l
                                    INNER JOIN SIOV2_179.dbo.POLIZAS p ON p.POLIZA = l.POLIZA 
                                    INNER JOIN Proceso.dbo.tmpcustomer_sioF tc ON tc.CLIENTE = p.CLIENTE
                                    INNER JOIN Proceso.dbo.tmpejecutivo_sio e ON l.PASSPORT = e.EJECUTIVO
                                    INNER JOIN SIOV2_179.dbo.EJECUTIVOS ej ON e.EJECUTIVO = ej.EJECUTIVO AND ej.EJECUTIVO <> 0
                                    WHERE l.TIPO = 0
                                    AND GENERAL <> 0
                                    AND p.STATUS IN (3,6)
                                    ORDER by GENERAL 
            """;

    public static final String COVERAGEWORKORDER = """
            SELECT 
                       0 as idWorkOrder 
                       , pa.ID_PLAN as idPlan
                       ,'description' = cov.DESCRIPCION 
                       ,RIGHT(c.VALOR,250) as insuredAmount 
                       ,c.DEDUCIBLE as deductible
                       , '' as coinsurance
                       , '' as coinsuranceTop
                       , 0 as annualAggregate
                       , 'a' as category
                       ,'status'  = 'ACTIVO'
                       , NULL as statusDate
                       , CURRENT_TIMESTAMP as createDate
                       , 0 as createUser
                       , 0 as statusUser
                       , 0 as idCoverageWorkOrderParent
                       , c.POLIZA as workOrderIdMl
                       ,'SIO' as sourceMl
                       FROM SIOV2_179.dbo.POLIZAS_COBERTURAS c with ( nolock )
                       INNER JOIN Proceso.dbo.tmpcoverage_sio pa with ( nolock )
            		ON pa.PAQUETE  = c.PAQUETE AND pa.COBERTURA = c.COBERTURA
                       INNER JOIN Proceso.dbo.COVERAGE cov with ( nolock ) ON cov.ID_PLAN = pa.ID_PLAN
                       INNER JOIN SIOV2_179.dbo.POLIZAS p with ( nolock ) ON c.POLIZA = p.POLIZA AND p.SERIE  =1
                       WHERE p.STATUS IN (3,6)
                       GROUP BY pa.ID_PLAN, cov.DESCRIPCION, c.VALOR, c.DEDUCIBLE, c.POLIZA
                       ORDER BY c.POLIZA 
            """;
    public static final String FIANZASDETALLES = """
                        select DISTINCT 
                    'idLineBusiness'                        = 6
                    ,'idSubLineBusiness'                     = 41
                    ,'insuredIdMl'  =  F.FIANZA
                    ,'idWorkorderMl' =     p.POLIZA
                    ,'policyNumber' = p.NO_POLIZA
                    ,'percentageBail' = CASE WHEN F.MONTO + F.MONTO_IVA > 0 THEN CASE WHEN F.MONTO=0 THEN F.MONTO_IVA ELSE F.MONTO END * 100.00 / CASE WHEN F.MONTO=0 THEN (F1.MONTO+F1.MONTO_IVA) ELSE F1.MONTO END ELSE 0.00 END
                    ,'preferredBeneficiary' = C1.NOMBRES + '' + C1.AP_PAT + '' + C1.AP_MAT
                    ,'contract' = CASE WHEN ISNULL(F.NO_FIANZA,'') = '' THEN  NO_POLIZA ELSE F.NO_FIANZA END 
                    ,'endObligation' =CASE WHEN  ISNULL(F.FEC_FIANZA, '') = '' THEN F.VIG_FIN ELSE F.FEC_FIANZA END
                    ,'folio' = ''
                    ,'startObligation' =  F.vig_ini
                    ,'contractAmount' = F.MONTO
                    ,'bailAmount' =  F.MONTO
                    ,'productOptionId' = PT.ID_KERNO
                    ,'project' = '-'
                    ,'relative' = P.NO_POLIZA
                    ,'rate' = convert( varchar(150) , C.TARIFA )
                    ,'bailTypeOptionId' = CASE P.RAMO WHEN 212 THEN 169 ELSE 39 END
                    ,'endGoodQuality' = NULL
                    ,'startGoodQuality' = NULL
                    ,'relative' = '-'
                    ,'consortium' = NULL
                    from SIOV2_179.dbo.FIANZAS F
                    INNER JOIN Proceso.dbo.FIANZATIPOS PT ON F.TIPO = PT.TIPO
                            INNER JOIN SIOV2_179.dbo.POLIZAS P ON F.POLIZA = P.POLIZA AND P.SERIE=2
                            LEFT JOIN SIOV2_179.dbo.FIANZAS F1 ON F1.FIANZA= F.FIANZA AND F1.SERIE=1
                            LEFT JOIN SIOV2_179.dbo.FIANZAS_TIPOS FT ON FT.TIPO= F.TIPO AND FT.STATUS=1
                            LEFT JOIN SIOV2_179.dbo.CIAS C ON C.CIA=F.CIA AND C.STATUS=1
                            inner JOIN SIOV2_179.dbo.MONEDA M ON M.MONEDA=F1.MONEDA
                            LEFT JOIN SIOV2_179.dbo.FIANZAS_PP FPP ON F.CIA=FPP.CIA AND CAST(F.FIANZA_MAESTRA AS INT)=FPP.ID
                            LEFT JOIN SIOV2_179.dbo.EJECUTIVOS ES ON ES.EJECUTIVO=F.EJECUTIVO
                            LEFT JOIN SIOV2_179.dbo.BENEFICIARIOS B ON B.BENEFICIARIO= F.BENEFICIARIO AND B.STATUS = 1
                            LEFT JOIN SIOV2_179.dbo.CLIENTES C1 ON C1.CLIENTE = F.CLIENTE AND C.STATUS = 1
                    WHERE P.STATUS IN (3,6)
                    ORDER BY contract 
            """;

    public static String POLIZAS_FALTANTES = """
            SELECT DISTINCT\s
                          'workorderIdMl'                         = p.POLIZA
                          ,'areaId'                                 = 1
                          ,'lineBusinessId'                        = RAM.ID_RAMOKERNO
                          ,'subLineBusinessId'                     = RAM.ID_SUBRAMOKERNO
                          ,'documentNumber'                         = p.NO_POLIZA
                          ,'renewable'                             = p.RENOVABLE
                         ,'customerId'                             = CL.CUSTOMER_ID
                          ,'addressId'                             = 1
                          ,'insurerId'                             = c.ID_INSURER
                          ,'agentId'                                 = AGS.ID_AGENT
                          ,'executiveId'                             = 475
                          ,'startDate'                            = FORMAT(p.VIGENCIA_DE ,'yyyy-MM-dd')
                          ,'endDate'                                 = FORMAT(p.VIGENCIA_A ,'yyyy-MM-dd')
                          ,'seniorityDate'                        = FORMAT(p.VIGENCIA_DE ,'yyyy-MM-dd')
                          ,'renovationNumber'                     = 1
                          ,'currencyTypeId'                         = CASE p.MONEDA WHEN 1 THEN 3 WHEN 2 THEN 1 ELSE p.MONEDA END
                          ,'exchangeRate'                         = CASE p.MONEDA WHEN 1 THEN 1 ELSE  RC.CAMBIO END\s
                          ,'paymentSpanId'                         = tps.ID_PAYMENT_SPAN
                          ,'sellerId'                             = te.ID
                          ,'productionPercentage'                    = 100
                          ,'catSponsorId'                            = NULL
                          ,'reference'                            = 'MIGRACION MTY'
                          ,'reference2'                             = p.POL_RENOVO
                          ,'reference3'                             = CONVERT( varchar(50), ts.ID )
                          ,'groupId'                              = isnull(ID_GROUPER, 39119)
                          ,'subGroupId'                             = NULL
                          ,'subSubGroupId'                         = NULL
                          ,'concept'                                = p.ETIQUETA
                          ,'otFolio'                                 = ''
                          ,'catAttentionStructureId'                 = RAM.idLinea
                          ,'catOfficeId'                             = 1
                          ,'observations'                          = p.NOTAS
                          ,'netPremium'                             = P.PRIMA_NETA--CONVERT( decimal(12,2) ,ISNULL(PA.PRIMA_NETA,P.PRIMA_NETA),3)
                          ,'policyRights'                         = 0
                          ,'policyRightsPercentage'                 = 0
                          ,'surcharge'                            = P.RECARGOS--CASE WHEN P.TIPO=2 THEN CONVERT(  decimal(12,2) ,ISNULL(PA.RECARGOS,P.RECARGOS),3) ELSE CONVERT( decimal(12,2),P.RECARGOS,3) END
                          ,'surchargePercentage'                    = 0
                          ,'shippingCost'                            = CASE WHEN P.TIPO=2 THEN CONVERT(  decimal(12,2) ,ISNULL(PA.DERECHO,P.DERECHO),3) ELSE CONVERT( decimal(12,2) ,P.DERECHO,3) END
                          ,'futures'                                = 0
                          ,'discount'                             = p.DESCUENTO
                          ,'discountPercentage'                     = 0
                          ,'administrationCost'                    = 0
                          ,'commissionMaquilaPercentage'             = 0
                          ,'commissionMaquilaAmount'                 = 0
                          ,'maquilaCost'                             = 0
                          ,'subtotal'                             =  P.PRIMA_TOTAL  - p.IVA --CASE WHEN P.TIPO=2 THEN CONVERT(VARCHAR(30),ISNULL(PA.PRIMA_TOTAL,P.PRIMA_TOTAL),3) ELSE CONVERT(VARCHAR(30),P.PRIMA_TOTAL,3) END - p.IVA
                          ,'iva'                                     = P.IVA-- CASE WHEN P.TIPO=2 THEN CONVERT( decimal(12,2) ,ISNULL(PA.IVA,P.IVA),3) ELSE CONVERT( decimal(12,2) ,P.IVA,3) END
                          ,'ivaPercentage'                         = p.IMPUESTO
                          ,'totalPremium'                            =P.PRIMA_TOTAL  --CASE WHEN P.TIPO=2 THEN CONVERT( decimal(12,2) ,ISNULL(PA.PRIMA_TOTAL,P.PRIMA_TOTAL),3) ELSE CONVERT( decimal(12,2) ,P.PRIMA_TOTAL,3) END
                          ,'commission'                            = 0
                          ,'commissionPercentage'                 = CASE ISNULL(PCOM.PRIMA_NETA,0) WHEN 0 THEN CASE P.COMISION WHEN 0 THEN ISNULL(CMAT.PRIMA_NETA,ISNULL(CMAT2.PRIMA_NETA,0)) ELSE P.COMISION END ELSE     CASE ISNULL(ISNULL(PA.PRIMA_NETA,P.PRIMA_NETA),0) WHEN 0 THEN 0 ELSE ROUND(((100 * (PCOM.PRIMA_NETA/CASE WHEN P1.MONEDA <> 1 THEN ISNULL(ISNULL(TC1.TCAMBIO,TC2.TCAMBIO),1) ELSE 1 END))/CASE WHEN ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA)=0 THEN 1 ELSE ISNULL(PA2.PRIMA_NETA,P1.PRIMA_NETA) END),2) END END
                          ,'dateCapture'                             = FORMAT(p.FEC_REGISTRO,'yyyy-MM-dd')
                          ,'dateIssue'                             = FORMAT(p.FEC_EMISION,'yyyy-MM-dd')
                          ,'dateReceived'                         = FORMAT(p.FECHA,'yyyy-MM-dd')
                          ,'dateShip'                                = FORMAT(p.FECHA,'yyyy-MM-dd')
                          ,'folio'                                = convert( varchar(100), p.SERIE)
                          ,'status'                                 = 'ACTIVO'
                          ,'createUser'                             = tep.ID
                          --SELECT COUNT(*)
                         FROM  SIOV2_179..POLIZAS P WITH(NOLOCK)
                        LEFT OUTER JOIN Proceso.dbo.ID_WORK_ORDER_ID_ML IL ON P.POLIZA = IL.POLIZA
                          INNER JOIN Proceso.dbo.tmpisurer_sioF C WITH(NOLOCK) ON C.CIA=P.CIA
                         INNER JOIN Proceso.dbo.tmpcustomer_sioF CL WITH(NOLOCK) ON CL.CLIENTE=P.CLIENTE
                          INNER JOIN SIOV2_179..GRUPOS_DET_SIOV3 GD3 WITH(NOLOCK) ON GD3.POLIZA=P.POLIZA AND GD3.STATUS=1
                          INNER JOIN SIOV2_179..GRUPOS_SIOV3 G3 WITH(NOLOCK) ON G3.GRUPO=GD3.GRUPO AND G3.AGENTE=1 AND G3.STATUS=1
            
                          inner JOIN SIOV2_179..EJECUTIVOS E WITH(NOLOCK) ON E.EJECUTIVO=G3.EJECUTIVO
                          LEFT JOIN SIOV2_179..EJECUTIVOS E2 WITH(NOLOCK) ON E2.EJECUTIVO=P.EJECUTIVO AND E2.STATUS=1
                          INNER JOIN SIOV2_179..RAMO R WITH(NOLOCK) ON R.RAMO=P.RAMO
                          INNER JOIN Proceso.dbo.tmpagent_sioF AGS WITH(NOLOCK) ON AGS.id_CIA=C.CIA AND AGS.AGENT_key=P.AGENTE
                          INNER JOIN Proceso.dbo.RAMO RAM WITH(NOLOCK) ON RAM.ID_SUBRAMO=P.RAMO  AND RAM.ID_RAMO = P.TIPO
                          INNER JOIN SIOV2_179..MONEDA M WITH(NOLOCK) ON M.MONEDA=P.MONEDA
                          INNER JOIN Proceso.dbo.tmpPaymentSpan_SIO tps ON p.FORPAG = tps.FORMPAG
                          INNER JOIN SIOV2_179..FORCOB FC WITH(NOLOCK) ON FC.FORCOB=P.CAT
                          LEFT JOIN SIOV2_179..POLIZAS P1 WITH(NOLOCK) ON P1.POLIZA=P.POLIZA AND P1.SERIE=1
                          LEFT JOIN SIOV2_179..POL_AUTOS PA WITH(NOLOCK) ON PA.POLIZA=P.POLIZA AND PA.SERIE=P.SERIE
                          LEFT JOIN SIOV2_179..POL_AUTOS PA2 WITH(NOLOCK) ON PA2.POLIZA=P.POLIZA AND PA2.SERIE=1 AND PA2.INCISO=1
                          LEFT JOIN SIOV2_179..POL_AUTOS PA1 WITH(NOLOCK) ON PA1.POLIZA=P.POLIZA AND PA1.INCISO=PA.INCISO AND PA1.SERIE=(SELECT MAX(SERIE) FROM SIOV2_179..POL_AUTOS WHERE POLIZA=P.POLIZA AND STATUS=1)
                          LEFT JOIN SIOV2_179..RECIBOS RC WITH(NOLOCK) ON RC.POLIZA=P.POLIZA AND RC.SERIE=P.SERIE AND RC.RECIBO=1 AND RC.INCISO=(SELECT MIN(INCISO) FROM SIOV2_179..RECIBOS WHERE POLIZA=RC.POLIZA AND SERIE=RC.SERIE AND RECIBO=1)
                          LEFT JOIN SIOV2_179..POLIZAS_COMISIONES PCOM WITH(NOLOCK) ON PCOM.POLIZA=P.POLIZA AND PCOM.SERIE=1 AND PCOM.INCISO=1
                          LEFT JOIN SIOV2_179..tCAMBIO TC1 WITH(NOLOCK) ON TC1.CIA=P.CIA AND TC1.MONEDA=P.MONEDA AND TC1.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179..TCAMBIO WHERE CIA=P.CIA AND MONEDA=P.MONEDA AND FECHA<ISNULL(PCOM.FECHA,GETDATE()))
                          LEFT JOIN SIOV2_179..tCAMBIO TC2 WITH(NOLOCK) ON TC2.CIA=9999  AND TC2.MONEDA=P.MONEDA AND TC2.FECHA=(SELECT MAX(FECHA) FROM SIOV2_179..TCAMBIO where CIA=9999  AND MONEDA=P.MONEDA AND FECHA<ISNULL(PCOM.FECHA,GETDATE()))
                          INNER JOIN SIOV2_179..SOCIOS S WITH(NOLOCK) ON S.SOCIO>0
                          LEFT JOIN SIOV2_179..COMISIONES_MAT CMAT WITH(NOLOCK) ON CMAT.CIA=P.CIA AND CMAT.TIPO=P.TIPO AND CMAT.RAMO=P.RAMO AND CMAT.AGENTE=P.AGENTE
                          LEFT JOIN SIOV2_179..COMISIONES_MAT CMAT2 WITH(NOLOCK) ON CMAT2.CIA=P.CIA AND CMAT2.TIPO=P.TIPO AND CMAT2.RAMO=P.RAMO AND CMAT2.AGENTE=''
                          LEFT JOIN SIOV2_179..GRUPOS_SIOV3 G31 WITH(NOLOCK) ON G31.GRUPO=(SELECT TOP 1 IGDS.GRUPO
                            FROM SIOV2_179..GRUPOS_DET_SIOV3 IGDS WITH(NOLOCK)
                                  INNER JOIN SIOV2_179..GRUPOS_SIOV3 IGS WITH(NOLOCK) ON IGS.GRUPO=IGDS.GRUPO AND IGS.AGENTE=0 AND IGS.STATUS=1
                                  WHERE IGDS.POLIZA=P.POLIZA AND IGDS.STATUS=1)
                          INNER JOIN Proceso.dbo.tmpseller_sioF te ON te.CLIENTE = G3.EJECUTIVO
                          INNER JOIN Proceso.dbo.tmpejecutivo_sio ts ON p.EJECUTIVO = ts.EJECUTIVO
                          INNER JOIN Proceso.dbo.tmpejecutivo_sio tep ON p.PASS_CREACION  = tep.EJECUTIVO
                          LEFT JOIN PROCESO.DBO.tmpgrupo_sio tgs2 ON G31.GRUPO = tgs2.GRUPO
                              LEFT OUTER JOIN SIOV2_179..vVendedoresAER v   WITH(NOLOCK) ON  G3.GRUPO  = v.GRUPO
            
                           WHERE P.STATUS IN(3,6)
                           AND IL.POLIZA IS null
                           AND P.SERIE = 1
                         AND P.TIPO <> 8
                         --and p.NO_POLIZA = '1030282126'
                           group by P.POLIZA ,P.SERIE,P1.NO_POLIZA,P.ETIQUETA,P.CLIENTE,CL.CUSTOMER_ID
                           , P.NOTAS,RC.CAMBIO
                              ,P.SERIE,P.ENDOSO,P.STATUS, P.CAT, P.TIPO, P.RENOVABLE, p.DESCUENTO, P.IMPUESTO, P.FECHA
                              , RAM.ID_RAMOKERNO    ,RAM.ID_SUBRAMOKERNO, RAM.idLinea
                              ,P.AGENTE,C.ID_INSURER
                              ,G3.NOMBRE,P.VIGENCIA_DE,P.VIGENCIA_A, P.PRIMA_NETA,P.MONEDA,P.PRIMA_NETA,PA.PRIMA_NETA,
                              P.DERECHO,PA.DERECHO,p.recargos,pA.recargos,p.iva,pA.iva,p.prima_total,pA.prima_total,P.COMISION,P.FEC_CREACION--, E4.NOMBRE
                              , M.ABREVIA
                              ,p1.status,CL.CLIENTE
                              ,P.FEC_REGISTRO,P.FEC_EMISION,p.NO_POLIZA
                              ,P.POL_RENOVO, RC.STATUS,RC.PRIMA_TOTAL
                              ,PA.PRIMA_NETA, PA.INCISO, PA.MODELO, PA.DESCRIPCION, PA.CONDUCTOR, PA.NO_SERIE, PA.REFERENCIA1, P.SE_RENOVO,
                              PA1.PRIMA_NETA, PA1.INCISO, PA1.MODELO, PA1.DESCRIPCION, PA1.CONDUCTOR, PA1.NO_SERIE, PA1.REFERENCIA1,  P1.RENOVABLE, FC.DESCRIPCION, P.ENDOSOID
                              , CMAT.PRIMA_NETA, CMAT2.PRIMA_NETA,
                              PCOM.PRIMA_NETA,P1.TIPO,P1.MONEDA,RC.PRIMA_NETA,PA2.PRIMA_NETA,P1.PRIMA_NETA
                              , v.st_negocio, v.st_oficina
                          ,G31.NOMBRE ,TC1.TCAMBIO,TC2.TCAMBIO,P1.DESCUENTO
                          , tps.ID_PAYMENT_SPAN
                          , ts.ID
                          , tep.ID
                          , te.ID
                          , ID_GROUPER, AGS.ID_AGENT
                          ORDER BY P.POLIZA 
            """;

}
