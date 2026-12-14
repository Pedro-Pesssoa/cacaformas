package br.edu.ufersa.cacaformas.recognition

import android.graphics.Bitmap
import br.edu.ufersa.cacaformas.domain.model.FormaGeometrica

interface ReconhecedorDeForma {
    fun identificarForma(imagem: Bitmap): FormaGeometrica?
}
